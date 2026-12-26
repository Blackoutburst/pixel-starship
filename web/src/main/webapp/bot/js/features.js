// Turns the screen into the 176 numbers the network gets. This is the input it was trained with ("version 2"), in the
// same 32-bit arithmetic, so that the bot chooses here what it would choose in training. All of the input is in this
// file; when the training changes it, this file and bot.json have to change together (policy.js checks that they fit).
//
//   0 to 9      ship x, y; flying speed; shields up to 5; the keys held now (right, down, half speed); pickup: there, x, y
//   10 to 27    for each direction: how long there is any way out, and how many places are left at the end (Reach)
//   28 to 45    for each direction: how long it stays free when kept, and how far behind the best that is
//   46 to 115   the 10 most urgent things that hurt: there, distance x, y, width, height, speed x, y
//   116 to 175  enemies of each of the 4 types in 15 bands above and below the ship
//
// A direction is a number from 0 to 8: (right + 1) * 3 + (down + 1), with right and down -1, 0 or 1.

import { HEIGHT, HIT_FROM, HIT_TO, MOVE, SHIP, WIDTH, World } from './world.js';

const f = Math.fround;

// Frames between two choices, and also the delay before a choice works.
export const FRAMES = 6;
export const DIRECTIONS = 9;
export const STAY = 4;
export const right = (direction) => Math.floor(direction / 3) - 1;
export const down = (direction) => direction % 3 - 1;

const VISIBLE_SHIELDS = 5; // the shield is drawn with an opacity of 0.2 per shield, so 5 and 10 look the same
const SELF = 10;
const HAZARDS = 10;
const PER_HAZARD = 7;
const AHEAD = 60;
const BANDS = 15;
const BAND = 90;
const TYPES = 4;
export const INPUT_SIZE = SELF + 4 * DIRECTIONS + HAZARDS * PER_HAZARD + BANDS * TYPES;

const SPAN_X = WIDTH - SHIP;
const SPAN_Y = HEIGHT - SHIP;
const LARGEST_FLOAT = 3.4028234663852886e38;

const clamp = (value, most) => Math.max(0, Math.min(most, value));

// Where could the ship still be in 1.2 seconds when everything on the screen flies straight on? All ways at once: a map
// of 30x30 pixel cells, moved on 3 frames at a time. A row of the map is 64 bits in two numbers, a bit for each place.
const STEP = 3;
const CELL = MOVE * STEP;
const STEPS = 24;
const ROWS = Math.floor(SPAN_Y / CELL) + 1;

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

class Reach {
  // Steps until there is no way out, STEPS + 1 when there is one; and how many cells are left at the end.
  time = new Int32Array(DIRECTIONS);
  room = new Int32Array(DIRECTIONS);

  #free = new Int32Array((STEPS + 1) * ROWS * 2);
  #now = new Int32Array(ROWS * 2);
  #next = new Int32Array(ROWS * 2);

  look(world, held) {
    const x = clamp(f(world.shipX + right(held) * MOVE * FRAMES), SPAN_X);
    const y = clamp(f(world.shipY + down(held) * MOVE * FRAMES), SPAN_Y);
    this.column = Math.trunc(f(x / CELL));
    this.row = Math.trunc(f(y / CELL));
    this.firstX = f(x - this.column * CELL);
    this.firstY = f(y - this.row * CELL);
    this.columns = this.column + Math.trunc(f(f(SPAN_X - x) / CELL)) + 1;
    this.rows = this.row + Math.trunc(f(f(SPAN_Y - y) / CELL)) + 1;
    const low = bits(0, this.columns - 1, 0);
    const high = bits(0, this.columns - 1, 32);
    for (let i = 0; i < this.#free.length; i += 2) {
      this.#free[i] = low;
      this.#free[i + 1] = high;
    }
    for (let i = 0; i < world.hazards; i++) this.#block(world, i);
    for (let direction = 0; direction < DIRECTIONS; direction++) this.#follow(direction);
  }

  #block(world, i) {
    const shot = world.shot[i];
    const vx = world.vx[i];
    const vy = world.vy[i];
    // The same frame offsets as in firstHit.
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
    // The chosen keys are held for 6 frames, two steps. After that every way is open.
    for (let t = 1; t <= FRAMES / STEP; t++) {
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
    let first = r;
    let last = r;
    for (let t = FRAMES / STEP + 1; t <= STEPS; t++) {
      first = Math.max(0, first - 1);
      last = Math.min(rows - 1, last + 1);
      let any = 0;
      for (let k = first; k <= last; k++) {
        let low = now[k * 2];
        let high = now[k * 2 + 1];
        if (k > 0) {
          low |= now[k * 2 - 2];
          high |= now[k * 2 - 1];
        }
        if (k + 1 < rows) {
          low |= now[k * 2 + 2];
          high |= now[k * 2 + 3];
        }
        const at = (t * ROWS + k) * 2;
        const newLow = (low | low << 1 | low >>> 1 | high << 31) & free[at];
        const newHigh = (high | high << 1 | low >>> 31 | high >>> 1) & free[at + 1];
        next[k * 2] = newLow;
        next[k * 2 + 1] = newHigh;
        any |= newLow | newHigh;
      }
      [now, next] = [next, now];
      if (!any) {
        this.time[direction] = t;
        this.room[direction] = 0;
        return;
      }
    }
    let cells = 0;
    for (let i = first * 2; i <= last * 2 + 1; i++) cells += countBits(now[i]);
    this.time[direction] = STEPS + 1;
    this.room[direction] = cells;
  }
}

// The frame of the first hit when the ship keeps the held keys for 6 frames and then goes this way until frame 60;
// 61 when there is none. Everything on the screen flies straight on.
function firstHit(world, held, direction) {
  let x = world.shipX;
  let y = world.shipY;
  for (let frame = 1; frame <= AHEAD; frame++) {
    const way = frame <= FRAMES ? held : direction;
    const beforeX = x;
    const beforeY = y;
    x = clamp(f(x + right(way) * MOVE), SPAN_X);
    y = clamp(f(y + down(way) * MOVE), SPAN_Y);
    if (hit(world, frame, beforeX, beforeY, x, y)) return frame;
  }
  return AHEAD + 1;
}

function hit(world, frame, beforeX, beforeY, x, y) {
  const size = HIT_TO - HIT_FROM;
  const shotTop = f(y + HIT_FROM);
  const otherTop = f(beforeY + HIT_FROM);
  // The camera moves on at the end of each frame, after everything has met. So the ship is one frame of flight further
  // left when a shot is checked. Asteroids are checked before the ship moves: that is one more.
  const shotLeft = f(f(x - world.speed) + HIT_FROM);
  const otherLeft = f(f(beforeX - f(2 * world.speed)) + HIT_FROM);
  for (let i = 0; i < world.hazards; i++) {
    const shot = world.shot[i];
    const top = shot ? shotTop : otherTop;
    const hy = f(world.y[i] + f(world.vy[i] * frame));
    if (f(top + size) <= hy || top >= f(hy + world.h[i])) continue;
    const left = shot ? shotLeft : otherLeft;
    const hx = f(world.x[i] + f(world.vx[i] * frame));
    if (f(left + size) > hx && left < f(hx + world.w[i])) return true;
  }
  return false;
}

export class Features {
  values = new Float32Array(INPUT_SIZE);

  #reach = new Reach();
  #free = new Int32Array(DIRECTIONS);
  #merged = new World();
  #order = new Float32Array(this.#merged.x.length);

  // The input for this screen, while the keys of direction `held` are down for 6 more frames.
  read(world, held) {
    const out = this.values.fill(0);
    let at = 0;
    out[at++] = f(world.shipX / 960) - 1;
    out[at++] = f(world.shipY / 540) - 1;
    out[at++] = world.speed / 21;
    out[at++] = Math.min(world.shield, VISIBLE_SHIELDS) / VISIBLE_SHIELDS;
    out[at++] = right(held);
    out[at++] = down(held);
    out[at++] = 0; // half speed: part of the input, but this bot never uses it
    if (world.item) {
      out[at] = 1;
      out[at + 1] = f(f(world.item.x - world.shipX) - SHIP / 2) / 960;
      out[at + 2] = f(f(world.item.y - world.shipY) - SHIP / 2) / 540;
    }
    at += 3;

    this.#reach.look(world, held);
    for (let d = 0; d < DIRECTIONS; d++) {
      out[at++] = this.#reach.time[d] / (STEPS + 1);
      out[at++] = f(Math.log1p(this.#reach.room[d])) / f(7.6); // a free screen has nearly 2000 cells
    }

    let longest = 0;
    for (let d = 0; d < DIRECTIONS; d++) {
      this.#free[d] = firstHit(world, held, d);
      longest = Math.max(longest, this.#free[d]);
    }
    for (const free of this.#free) {
      out[at++] = (free - 1) / AHEAD;
      out[at++] = Math.min(1, (longest - free) / 6);
    }

    this.#nearest(world, out, at);
    at += HAZARDS * PER_HAZARD;

    for (let i = 0; i < world.enemies; i++) {
      const band = clamp(f(f(f(world.enemyY[i] - world.shipY) / BAND) + Math.floor(BANDS / 2)), BANDS - 1);
      const low = Math.min(BANDS - 2, Math.trunc(band));
      const part = f(band - low);
      const place = at + world.enemyType[i] * BANDS + low;
      out[place] += f(1 - part) / 2;
      out[place + 1] += part / 2;
    }
    return out;
  }

  // Writes the most urgent things that hurt: by the time until they are level with the ship. What is already behind the
  // ship comes last.
  #nearest(world, out, at) {
    this.#merge(world);
    const m = this.#merged;
    const order = this.#order;
    const middleX = f(world.shipX + SHIP / 2);
    const middleY = f(world.shipY + SHIP / 2);
    const front = f(world.shipX + HIT_TO);
    const back = f(world.shipX + HIT_FROM);
    for (let i = 0; i < m.hazards; i++) {
      const gap = f(m.x[i] - front);
      const behind = f(f(m.x[i] + m.w[i]) - back);
      const beside = Math.abs(f(f(m.y[i] + m.h[i] / 2) - middleY));
      order[i] = behind < 0 ? 1000 - behind : f(Math.max(0, gap) / -m.vx[i]) + f(beside / 100);
    }
    for (let n = 0; n < HAZARDS; n++) {
      let next = -1;
      for (let i = 0; i < m.hazards; i++) {
        if (order[i] < LARGEST_FLOAT && (next < 0 || order[i] < order[next])) next = i;
      }
      if (next < 0) break;
      order[next] = LARGEST_FLOAT;
      const place = at + n * PER_HAZARD;
      out[place] = 1;
      out[place + 1] = f(m.x[next] - middleX) / 960;
      out[place + 2] = f(f(m.y[next] + m.h[next] / 2) - middleY) / 540;
      out[place + 3] = m.w[next] / 100;
      out[place + 4] = m.h[next] / 100;
      out[place + 5] = m.vx[next] / 20;
      out[place + 6] = m.vy[next] / 10;
    }
  }

  // The pink ship fires a shot every frame for 100 frames. To the eye that is one beam, so it is one here as well.
  #merge(world) {
    const m = this.#merged;
    m.hazards = 0;
    for (let i = 0; i < world.hazards; i++) {
      const [x, y, w, h] = [world.x[i], world.y[i], world.w[i], world.h[i]];
      const beam = world.shot[i] && f(world.vx[i] + world.speed) < -15;
      if (beam && this.#join(x, y, w, h)) continue;
      m.hazard(x, y, w, h, world.vx[i], world.vy[i], beam);
    }
  }

  #join(x, y, w, h) {
    const m = this.#merged;
    const end = f(x + w);
    for (let j = m.hazards - 1; j >= 0; j--) {
      const joinedEnd = f(m.x[j] + m.w[j]);
      if (m.shot[j] && Math.abs(f(f(f(m.y[j] + m.h[j] / 2) - y) - h / 2)) < 25
          && x <= f(joinedEnd + 5) && end >= f(m.x[j] - 5)) {
        const toRight = Math.max(joinedEnd, end);
        const bottom = Math.max(f(m.y[j] + m.h[j]), f(y + h));
        m.x[j] = Math.min(m.x[j], x);
        m.y[j] = Math.min(m.y[j], y);
        m.w[j] = toRight - m.x[j];
        m.h[j] = bottom - m.y[j];
        return true;
      }
    }
    return false;
  }
}
