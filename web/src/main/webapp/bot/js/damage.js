// The hit count: how many shields will the best way from here cost? Only what is on the screen now is used, and everything
// flies straight on; the ship's own shots clearing the way are left out. Added are the shots that a player who watches
// would expect too: the rest of a beam that is being fired, and what the enemies on the screen fire next (rhythm.js).
// (rl.Damage in the training, in the same 32-bit arithmetic.)
//
// The map is worked out backwards: after t steps, from which places can the ship get to the end with at most k hits? A step
// is one choice of the bot, 6 frames. A row is one number, a bit for each place, 60 pixels apart. A thing is paid for in the
// frame in which it first touches the ship.

import { DIRECTIONS, down, FRAMES, right } from './directions.js';
import { EVERY, MUZZLE_X, MUZZLE_Y, SIZE, turned } from './rhythm.js';
import { firing, HEIGHT, HIT_FROM, HIT_TO, MOVE, PINK, SHIP, WIDTH, World } from './world.js';

const f = Math.fround;
const SPAN_X = WIDTH - SHIP;
const SPAN_Y = HEIGHT - SHIP;
const CELL = MOVE * FRAMES;
const STEPS = 12;
const END = FRAMES + STEPS * FRAMES;
const MOST = 8; // more hits than this are not told apart
const ROWS = Math.floor(SPAN_Y / CELL) + 1;
const SHOT_SPEED = 14;
const BEAM_SHOTS = 100;
export const AHEAD = 60;
const TALL = HIT_TO - HIT_FROM;
// Each kind of enemy shot: speed over the screen without the ship's flight, and its place beside the muzzle.
const angles = [-2, -1, 0, 1, 2].map((k) => 20 * k * (Math.PI / 180));
const SHOTS = [
  angles.map((angle) => ({ vx: f(f(-Math.cos(angle)) * SHOT_SPEED), vy: f(f(Math.sin(angle)) * SHOT_SPEED), beside: 0 })),
  [-1, 0, 1].map((k) => ({ vx: -SHOT_SPEED, vy: 0, beside: k * SIZE * 3 / 8 })),
  [{ vx: -SHOT_SPEED, vy: 0, beside: 0 }],
  [{ vx: -1.5 * SHOT_SPEED, vy: 0, beside: 0 }],
];

const clamp = (value, most) => Math.max(0, Math.min(most, value));
const offset = (at) => f(at - Math.trunc(f(at / CELL)) * CELL);
// The first place that is more than this far from the first one, and the last one that is less.
const above = (at) => Math.floor(f(at / CELL)) + 1;
const below = (at) => Math.ceil(f(at / CELL)) - 1;
const bits = (from, to) => (from > to ? 0 : -1 >>> 31 - (to - from) << from);

export class Damage {
  // For each direction: hits in the 12 frames until the next choice works.
  soon = new Int32Array(DIRECTIONS);
  // These and the fewest hits possible after them, 1.3 s in all; at most MOST more than soon.
  least = new Int32Array(DIRECTIONS);
  // Hits within one second when it is kept.
  kept = new Int32Array(DIRECTIONS);
  // Frames until the first hit when it is kept, 61 when there is none; and the same for only what is on the screen.
  free = new Int32Array(DIRECTIONS);
  freeSeen = new Int32Array(DIRECTIONS);

  // [row][move][k]: the places in this row from which more than k things hit the ship for the first time in this move.
  #over = new Int32Array(ROWS * DIRECTIONS * MOST);
  // [row]: so many of the k of #over are in use in this step.
  #deepest = new Int32Array(ROWS);
  // The places the ship can be at when a step begins: only those are worked out.
  #fromRow = 0;
  #toRow = 0;
  #fromColumn = 0;
  #toColumn = 0;
  // For one thing: [frame of the step][left, stay, right or up, stay, down] the places from which it is touched then.
  #touchX = new Int32Array((FRAMES + 1) * 3);
  #fromY = new Int32Array((FRAMES + 1) * 3);
  #toY = new Int32Array((FRAMES + 1) * 3);
  // [k][row]: the places from which at most k hits are enough.
  #now = new Int32Array(MOST * ROWS);
  #next = new Int32Array(MOST * ROWS);
  // Asteroids that hit in the 13th frame, where the ship was after 12.
  #between = 0;
  #expected = new World();
  // For each direction: the place after 12 frames, and where the grid that holds it begins.
  #landX = new Float32Array(DIRECTIONS);
  #landY = new Float32Array(DIRECTIONS);
  #gridX = new Float32Array(DIRECTIONS);
  #gridY = new Float32Array(DIRECTIONS);
  #pathX = new Float32Array(AHEAD + 1);
  #pathY = new Float32Array(AHEAD + 1);

  look(seen, held) {
    const s = this.#expect(seen);
    const x = clamp(f(s.shipX + right(held) * CELL), SPAN_X);
    const y = clamp(f(s.shipY + down(held) * CELL), SPAN_Y);
    const left = offset(x);
    const top = offset(y);
    for (let d = 0; d < DIRECTIONS; d++) {
      this.#straight(s, seen.hazards, held, d);
      this.least[d] = this.soon[d] + this.#between;
      // Where the ship is when the choice after this one works. A wall may have stopped it off the grid: then the grid is
      // laid from there.
      const toX = f(x + right(d) * CELL);
      const toY = f(y + down(d) * CELL);
      this.#landX[d] = clamp(toX, SPAN_X);
      this.#landY[d] = clamp(toY, SPAN_Y);
      this.#gridX[d] = this.#landX[d] === toX ? left : offset(this.#landX[d]);
      this.#gridY[d] = this.#landY[d] === toY ? top : offset(this.#landY[d]);
    }
    let done = 0;
    for (let first = 0; first < DIRECTIONS; first++) {
      if (done >> first & 1) continue;
      const firstX = this.#gridX[first];
      const firstY = this.#gridY[first];
      this.#map(s, firstX, firstY, firstX === left ? x : this.#landX[first], firstY === top ? y : this.#landY[first]);
      for (let d = first; d < DIRECTIONS; d++) {
        if (this.#gridX[d] !== firstX || this.#gridY[d] !== firstY) continue;
        done |= 1 << d;
        const c = Math.round(f(f(this.#landX[d] - firstX) / CELL));
        const r = Math.round(f(f(this.#landY[d] - firstY) / CELL));
        let k = 0;
        while (k < MOST && !(this.#now[k * ROWS + r] >>> c & 1)) k++;
        this.least[d] += k;
      }
    }
  }

  // Works out #now for the places around (x, y), on the grid that begins at (firstX, firstY).
  #map(s, firstX, firstY, x, y) {
    const column = Math.round(f(f(x - firstX) / CELL));
    const row = Math.round(f(f(y - firstY) / CELL));
    const columns = Math.trunc(f(f(SPAN_X - firstX) / CELL)) + 1;
    const rows = Math.trunc(f(f(SPAN_Y - firstY) / CELL)) + 1;
    const all = bits(0, columns - 1);
    this.#now.fill(all);
    let free = true; // so far there is a way without a hit from every place
    for (let t = STEPS; t > 1; t--) {
      this.#fromRow = Math.max(0, row - t + 1);
      this.#toRow = Math.min(rows - 1, row + t - 1);
      this.#fromColumn = Math.max(0, column - t + 1);
      this.#toColumn = Math.min(columns - 1, column + t - 1);
      for (let i = 0; i < s.hazards; i++) this.#count(s, i, t, firstX, firstY);
      for (let r = this.#fromRow; r <= this.#toRow && free; r++) free = this.#deepest[r] === 0;
      if (!free) free = this.#back(rows, all);
      for (let r = this.#fromRow; r <= this.#toRow; r++) {
        if (this.#deepest[r] > 0) {
          this.#over.fill(0, r * DIRECTIONS * MOST, (r + 1) * DIRECTIONS * MOST);
          this.#deepest[r] = 0;
        }
      }
    }
  }

  // This direction kept for a second.
  #straight(s, onScreen, held, d) {
    const pathX = this.#pathX;
    const pathY = this.#pathY;
    pathX[0] = s.shipX;
    pathY[0] = s.shipY;
    for (let t = 1; t <= AHEAD; t++) {
      const way = t <= FRAMES ? held : d;
      pathX[t] = clamp(f(pathX[t - 1] + right(way) * MOVE), SPAN_X);
      pathY[t] = clamp(f(pathY[t - 1] + down(way) * MOVE), SPAN_Y);
    }
    const speed = s.speed;
    const left = f(f(Math.min(pathX[0], pathX[FRAMES], pathX[AHEAD]) - f(2 * speed)) + HIT_FROM);
    const most = f(Math.max(pathX[0], pathX[FRAMES], pathX[AHEAD]) + HIT_TO);
    const top = f(Math.min(pathY[0], pathY[FRAMES], pathY[AHEAD]) + HIT_FROM);
    const bottom = f(Math.max(pathY[0], pathY[FRAMES], pathY[AHEAD]) + HIT_TO);
    let soon = 0;
    let between = 0;
    let kept = 0;
    let free = AHEAD + 1;
    let freeSeen = AHEAD + 1;
    for (let i = 0; i < s.hazards; i++) {
      const x = s.x[i];
      const y = s.y[i];
      const w = s.w[i];
      const h = s.h[i];
      const vx = s.vx[i];
      const vy = s.vy[i];
      const end = f(y + f(vy * AHEAD));
      if (f(Math.max(y, end) + h) <= top || Math.min(y, end) >= bottom || vx >= 0) continue;
      // Only the frames in which it is level with the way of the ship.
      const from = Math.max(1, Math.trunc(f(f(x - most) / -vx)));
      const to = Math.min(AHEAD, Math.trunc(f(f(f(x + w) - left) / -vx)) + 1);
      // The camera moves on at the end of each frame, after everything has met. So the ship is one frame of flight further
      // left when a shot is checked. Asteroids are checked before the ship moves: that is one more.
      const late = s.shot[i] ? 0 : 1;
      const flight = f((1 + late) * speed);
      for (let t = from; t <= to; t++) {
        const shipTop = f(pathY[t - late] + HIT_FROM);
        const hy = f(y + f(vy * t));
        if (f(shipTop + TALL) <= hy || shipTop >= f(hy + h)) continue;
        const shipLeft = f(f(pathX[t - late] - flight) + HIT_FROM);
        const hx = f(x + f(vx * t));
        if (f(shipLeft + TALL) <= hx || shipLeft >= f(hx + w)) continue;
        kept++;
        if (t <= 2 * FRAMES) soon++;
        // It meets the ship at its place after 12 frames: whatever comes next, this is paid.
        if (late === 1 && t === 2 * FRAMES + 1) between++;
        if (t < free) free = t;
        if (i < onScreen && t < freeSeen) freeSeen = t;
        break;
      }
    }
    this.soon[d] = soon;
    this.#between = between;
    this.kept[d] = kept;
    this.free[d] = free;
    this.freeSeen[d] = freeSeen;
  }

  // Marks, for each of the nine moves, the places from which the ship first touches this thing during the step. What
  // touches the ship already at the place where the step begins was paid for before: every thing hits once and is gone.
  #count(s, i, t, firstX, firstY) {
    const late = s.shot[i] ? 0 : 1; // an asteroid meets the ship where it was one frame before
    const frame = t * FRAMES + late;
    const vx = s.vx[i];
    const vy = s.vy[i];
    const fromColumn = this.#fromColumn;
    const toColumn = this.#toColumn;
    const fromRow = this.#fromRow;
    const toRow = this.#toRow;
    // The ship touches it when its place is between these: x0 < x < x1 and y0 < y < y1.
    const x0 = f(f(f(f(s.x[i] + f(vx * frame)) + f((1 + late) * s.speed)) - HIT_TO) - firstX);
    const x1 = f(f(f(x0 + s.w[i]) + HIT_TO) - HIT_FROM);
    if (x1 <= (fromColumn - 1) * CELL || f(x0 + f(vx * FRAMES)) >= (toColumn + 1) * CELL) return;
    const y0 = f(f(f(s.y[i] + f(vy * frame)) - HIT_TO) - firstY);
    const y1 = f(f(f(y0 + s.h[i]) + HIT_TO) - HIT_FROM);
    const moreY = f(vy * FRAMES);
    if (Math.max(y1, f(y1 + moreY)) <= (fromRow - 1) * CELL || Math.min(y0, f(y0 + moreY)) >= (toRow + 1) * CELL) return;
    const touchX = this.#touchX;
    const fromY = this.#fromY;
    const toY = this.#toY;
    // The last frame of all belongs to the shots only: an asteroid would meet the ship there one frame later.
    const frames = t === STEPS ? FRAMES - late : FRAMES;
    let low = ROWS;
    let high = -1;
    for (let at = 0; at < (frames + 1) * 3; at++) {
      const n = Math.trunc(at / 3);
      const moved = f((at % 3 - 1) * MOVE * n - f(vy * n));
      const from = Math.max(fromRow, above(f(y0 - moved)));
      const to = Math.min(toRow, below(f(y1 - moved)));
      fromY[at] = from;
      toY[at] = to;
      if (n > 0 && from <= to) {
        if (from < low) low = from;
        if (to > high) high = to;
      }
    }
    if (low > high) return;
    let any = 0;
    for (let at = 0; at < (frames + 1) * 3; at++) {
      const n = Math.trunc(at / 3);
      const moved = f((at % 3 - 1) * MOVE * n - f(vx * n));
      const touched = bits(Math.max(fromColumn, above(f(x0 - moved))), Math.min(toColumn, below(f(x1 - moved))));
      touchX[at] = touched;
      any |= touched;
    }
    if (any === 0) return;
    for (let r = low; r <= high; r++) {
      const before = r >= fromY[1] && r <= toY[1] ? ~touchX[1] : -1;
      for (let way = 0; way < 3; way++) {
        let toLeft = 0;
        let stay = 0;
        let toRight = 0;
        for (let at = 3; at <= frames * 3; at += 3) {
          if (r >= fromY[at + way] && r <= toY[at + way]) {
            toLeft |= touchX[at];
            stay |= touchX[at + 1];
            toRight |= touchX[at + 2];
          }
        }
        this.#mark(r, way, toLeft & before);
        this.#mark(r, 3 + way, stay & before);
        this.#mark(r, 6 + way, toRight & before);
      }
    }
  }

  // One more hit for this move from these places.
  #mark(r, move, more) {
    if (more === 0) return;
    const at = (r * DIRECTIONS + move) * MOST;
    let k = 0;
    for (; k < MOST && more !== 0; k++) {
      const had = this.#over[at + k];
      this.#over[at + k] = had | more;
      more &= had;
    }
    if (k > this.#deepest[r]) this.#deepest[r] = k;
  }

  // One step back, for the places the ship can be at when the step begins: pay for the hits of a move, and go on from
  // there. True when there is a way without a hit from all of them.
  #back(rows, all) {
    const now = this.#now;
    const next = this.#next;
    const over = this.#over;
    const fromRow = this.#fromRow;
    const toRow = this.#toRow;
    const wanted = bits(this.#fromColumn, this.#toColumn);
    let free = false;
    let k = 0;
    for (let full = false; k < MOST && !full; k++) {
      full = true;
      for (let r = fromRow; r <= toRow; r++) {
        const deepest = this.#deepest[r];
        let places = 0;
        if (deepest === 0) {
          const at = k * ROWS + r;
          const from = now[at] | (r > 0 ? now[at - 1] : 0) | (r + 1 < rows ? now[at + 1] : 0);
          places = from | from << 1 | from >>> 1;
        } else {
          const deep = Math.min(k, deepest);
          for (let way = 0; way < 3; way++) {
            const row = r + way - 1;
            if (row < 0 || row >= rows) continue;
            const at = (r * DIRECTIONS + way) * MOST;
            for (let hits = 0; hits <= deep; hits++) {
              const to = now[(k - hits) * ROWS + row];
              if (to === 0) break; // with fewer hits from there on there is no more
              // With MOST hits every place is allowed; #over ends before that.
              places |= to << 1 & ~over[at + hits] | to & ~over[at + 3 * MOST + hits] | to >>> 1 & ~over[at + 6 * MOST + hits];
            }
          }
        }
        next[k * ROWS + r] = places & all;
        if ((places & wanted) !== wanted) full = false;
      }
      if (k === 0) free = full;
    }
    // When so many hits are enough from everywhere, more are as well.
    for (; k < MOST; k++) next.fill(all, k * ROWS + fromRow, k * ROWS + toRow + 1);
    this.#now = next;
    this.#next = now;
    return free;
  }

  // The screen, and the shots that are still to come: they start beyond the right edge here.
  #expect(s) {
    const e = this.#expected;
    e.shipX = s.shipX;
    e.shipY = s.shipY;
    e.speed = s.speed;
    e.hazards = s.hazards;
    for (const name of ['x', 'y', 'w', 'h', 'vx', 'vy', 'shot']) {
      const to = e[name];
      const from = s[name];
      for (let i = 0; i < s.hazards; i++) to[i] = from[i];
    }
    for (let n = 0; n < s.enemies; n++) {
      if (s.enemyNext[n] > 0) this.#coming(s, n, e);
      else if (s.enemyType[n] === PINK) this.#restOfBeam(s, n, e);
    }
    return e;
  }

  #restOfBeam(s, n, e) {
    const last = firing(s, n);
    if (last < 0) return;
    // Its line moves up or down with the ship: seen from the last two shots.
    let drift = 0;
    let fired = 0;
    for (let i = 0; i < s.hazards; i++) {
      if (!s.beam(i) || Math.abs(f(s.y[i] - s.y[last])) >= 60) continue;
      fired++;
      const gap = f(f(s.x[last] - s.x[i]) / -s.vx[last]);
      if (gap > 0.5 && gap < 1.5) drift = f(s.y[last] - s.y[i]);
    }
    for (let k = 1; k <= Math.min(BEAM_SHOTS - fired, END); k++) {
      e.add(f(s.x[last] - f(s.vx[last] * k)), f(s.y[last] + f(drift * k)), s.w[last], s.h[last], s.vx[last], 0, 1);
    }
  }

  // The shots that this enemy fires until the end of the last step. Until then each lies on its line, further back.
  #coming(s, n, e) {
    const type = s.enemyType[n];
    const row = type === PINK ? s.enemyBeam[n] : 1;
    const ahead = type === PINK ? 1.5 * SHOT_SPEED : SHOT_SPEED;
    const farthest = f(f(s.shipX + HIT_TO) + MOVE * END);
    const muzzle = WIDTH - SIZE + MUZZLE_X;
    let next = s.enemyNext[n];
    let y = s.enemyY[n];
    let turn = s.enemyTurn[n];
    for (let t = 1; t <= END; t++) {
      y = f(y + turn);
      if (turn !== 0) turn = turned(y, turn);
      if (t < next) continue;
      if (t >= next + row) {
        next += EVERY[type];
        continue;
      }
      // This one and all later ones come too late to meet the ship.
      if (f(muzzle - f(f(ahead + s.speed) * (END - t + 1))) > farthest) return;
      for (const shot of SHOTS[type]) {
        const vx = f(shot.vx - s.speed);
        e.add(f(muzzle + f(vx * (1 - t))), f(f(f(y + MUZZLE_Y) + shot.beside) + f(shot.vy * (1 - t))), 60, 12, vx, shot.vy, 1);
      }
    }
  }
}
