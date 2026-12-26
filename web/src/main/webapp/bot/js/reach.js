// Where could the ship still be in 1.2 seconds when everything on the screen flies straight on? All ways at once: a map
// of 30x30 pixel cells, looked at every 3 frames; but the ship turns only when the bot can choose, every 6. A row of the
// map is 64 bits in two numbers, a bit for each place. (rl.Reach in the training, in the same 32-bit arithmetic.)

import { DIRECTIONS, down, FRAMES, right } from './directions.js';
import { HEIGHT, HIT_FROM, HIT_TO, MOVE, SHIP, WIDTH } from './world.js';

const f = Math.fround;
const SPAN_X = WIDTH - SHIP;
const SPAN_Y = HEIGHT - SHIP;
const STEP = 3;
const HOLD = FRAMES / STEP; // steps from one choice to the next
const CELL = MOVE * STEP;
export const STEPS = 24;
const ROWS = Math.floor(SPAN_Y / CELL) + 1;

const clamp = (value, most) => Math.max(0, Math.min(most, value));

function countBits(n) {
  n -= n >>> 1 & 0x55555555;
  n = (n & 0x33333333) + (n >>> 2 & 0x33333333);
  return Math.imul(n + (n >>> 4) & 0x0f0f0f0f, 0x01010101) >>> 24;
}

// The bits from..to of one half of a row that starts at bit `first`.
function bits(from, to, first) {
  const low = Math.max(from - first, 0);
  const high = Math.min(to - first, 31);
  return low > high ? 0 : -1 >>> 31 - (high - low) << low;
}

export class Reach {
  // Steps until there is no way out, STEPS + 1 when there is one; and how many cells are left at the end.
  time = new Int32Array(DIRECTIONS);
  room = new Int32Array(DIRECTIONS);

  #free = new Int32Array((STEPS + 1) * ROWS * 2);
  #now = new Int32Array(ROWS * 2);
  #next = new Int32Array(ROWS * 2);
  #way = new Int32Array(ROWS * 2);
  #moved = new Int32Array(ROWS * 2);

  look(world, held) {
    const x = clamp(f(world.shipX + right(held) * MOVE * FRAMES), SPAN_X);
    const y = clamp(f(world.shipY + down(held) * MOVE * FRAMES), SPAN_Y);
    this.column = Math.trunc(f(x / CELL));
    this.row = Math.trunc(f(y / CELL));
    this.firstX = f(x - this.column * CELL);
    this.firstY = f(y - this.row * CELL);
    this.columns = this.column + Math.trunc(f(f(SPAN_X - x) / CELL)) + 1;
    this.rows = this.row + Math.trunc(f(f(SPAN_Y - y) / CELL)) + 1;
    this.allLow = bits(0, this.columns - 1, 0);
    this.allHigh = bits(0, this.columns - 1, 32);
    // The last column: a wall stops the ship there.
    this.lastLow = bits(this.columns - 1, this.columns - 1, 0);
    this.lastHigh = bits(this.columns - 1, this.columns - 1, 32);
    for (let i = 0; i < this.#free.length; i += 2) {
      this.#free[i] = this.allLow;
      this.#free[i + 1] = this.allHigh;
    }
    for (let i = 0; i < world.hazards; i++) this.#block(world, i);
    for (let direction = 0; direction < DIRECTIONS; direction++) this.#follow(direction);
  }

  #block(world, i) {
    const shot = world.shot[i];
    const vx = world.vx[i];
    const vy = world.vy[i];
    // Asteroids meet the ship one frame later than shots do, see hits in damage.js.
    const shift = shot ? world.speed : f(2 * world.speed + vx);
    const later = shot ? 0 : vy;
    const sweep = f(f(Math.abs(vx) * STEP) / 2);
    for (let t = 1; t <= STEPS; t++) {
      const frame = FRAMES + t * STEP;
      const hx = f(f(world.x[i] + f(vx * frame)) + shift);
      const end = f(f(f(hx + world.w[i]) + sweep) - HIT_FROM);
      if (end <= 0) return; // gone to the left, it does not come back
      const start = f(f(hx - sweep) - HIT_TO);
      const hy = f(f(world.y[i] + f(vy * frame)) + later);
      const from = Math.max(0, Math.floor(f(f(start - this.firstX) / CELL)) + 1);
      const to = Math.min(this.columns - 1, Math.ceil(f(f(end - this.firstX) / CELL)) - 1);
      if (from > to) continue;
      const top = Math.max(0, Math.floor(f(f(f(hy - HIT_TO) - this.firstY) / CELL)) + 1);
      const bottom = Math.min(this.rows - 1,
        Math.ceil(f(f(f(f(hy + world.h[i]) - HIT_FROM) - this.firstY) / CELL)) - 1);
      const low = ~bits(from, to, 0);
      const high = ~bits(from, to, 32);
      for (let at = (t * ROWS + top) * 2, last = (t * ROWS + bottom) * 2; at <= last; at += 2) {
        this.#free[at] &= low;
        this.#free[at + 1] &= high;
      }
    }
  }

  #follow(direction) {
    const free = this.#free;
    const { rows } = this;
    let c = this.column;
    let r = this.row;
    // The chosen keys are held for 6 frames. After that every way is open, with a turn at each choice.
    for (let t = 1; t <= HOLD; t++) {
      c = Math.max(0, Math.min(this.columns - 1, c + right(direction)));
      r = Math.max(0, Math.min(rows - 1, r + down(direction)));
      if (!(free[(t * ROWS + r) * 2 + (c >> 5)] >>> (c & 31) & 1)) {
        this.time[direction] = t;
        this.room[direction] = 0;
        return;
      }
    }
    let now = this.#now.fill(0);
    let next = this.#next.fill(0);
    now[r * 2 + (c >> 5)] = 1 << (c & 31);
    let low = r;
    let high = r;
    for (let t = HOLD; t < STEPS; t += HOLD) {
      next.fill(0);
      let alive = 0; // the most steps of this choice that one of the nine moves gets through
      for (let move = 0; move < DIRECTIONS; move++) {
        this.#way.set(now);
        let from = low;
        let to = high;
        for (let i = 1; i <= HOLD; i++) {
          if (!this.#move(right(move), down(move), from, to, (t + i) * ROWS * 2)) break;
          alive = Math.max(alive, i);
          from = Math.max(0, from - 1);
          to = Math.min(rows - 1, to + 1);
          if (i === HOLD) for (let k = from * 2; k <= to * 2 + 1; k++) next[k] |= this.#way[k];
        }
      }
      if (alive < HOLD) {
        this.time[direction] = t + alive + 1;
        this.room[direction] = 0;
        return;
      }
      low = Math.max(0, low - HOLD);
      high = Math.min(rows - 1, high + HOLD);
      [now, next] = [next, now];
    }
    // The places it can turn at lie 2 cells apart; each stands for 2x2 cells.
    let cells = 0;
    for (let k = low; k < Math.min(rows, high + HOLD); k++) {
      const left = now[k * 2] | (k > 0 ? now[k * 2 - 2] : 0);
      const far = now[k * 2 + 1] | (k > 0 ? now[k * 2 - 1] : 0);
      cells += countBits((left | left << 1) & this.allLow) + countBits((far | far << 1 | left >>> 31) & this.allHigh);
    }
    this.time[direction] = STEPS + 1;
    this.room[direction] = cells;
  }

  // Moves all places of #way one cell on; a wall stops the ship on that axis only. False when none is left.
  #move(toRight, toDown, from, to, open) {
    const way = this.#way;
    const moved = this.#moved.fill(0);
    let any = 0;
    for (let k = from; k <= to; k++) {
      let low = way[k * 2];
      let high = way[k * 2 + 1];
      if ((low | high) === 0) continue;
      if (toRight > 0) {
        high = (high << 1 | low >>> 31 | high & this.lastHigh) & this.allHigh;
        low = (low << 1 | low & this.lastLow) & this.allLow;
      } else if (toRight < 0) {
        low = low >>> 1 | high << 31 | low & 1;
        high >>>= 1;
      }
      const r = Math.max(0, Math.min(this.rows - 1, k + toDown));
      low &= this.#free[open + r * 2];
      high &= this.#free[open + r * 2 + 1];
      moved[r * 2] |= low;
      moved[r * 2 + 1] |= high;
      any |= low | high;
    }
    this.#way = moved;
    this.#moved = way;
    return any !== 0;
  }
}
