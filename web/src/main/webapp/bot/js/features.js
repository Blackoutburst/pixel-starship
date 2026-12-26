// Turns the screen into the 233 numbers the network gets. This is the input it was trained with ("version 3"), in the
// same 32-bit arithmetic, so that the bot chooses here what it would choose in training. When the training changes it,
// this file (with reach.js, damage.js and rhythm.js) and bot.json have to change together; policy.js checks that they fit.
//
//   0 to 9      ship x, y; flying speed; shields up to 5; the keys held now (right, down, half speed); pickup: there, x, y
//   10 to 27    for each direction: how long there is any way out, and how many places are left at the end (reach.js)
//   28 to 45    for each direction: how long it stays free when kept, and how far behind the best that is
//   46 to 115   the 10 most urgent things that hurt: there, distance x, y, width, height, speed x, y
//   116 to 175  enemies of each of the 4 types in 15 bands above and below the ship
//   176 to 220  for each direction (damage.js): hits soon; the fewest hits on any way; how many more than the best direction;
//               hits when it is kept; how long it stays free of shots still to come as well
//   221 to 232  the 3 pink ships with the nearest lines: there, distance up or down, firing now, distance to the right

import { AHEAD, Damage } from './damage.js';
import { DIRECTIONS, down, right } from './directions.js';
import { Reach, STEPS } from './reach.js';
import { firing, HIT_FROM, HIT_TO, PINK, SHIP, World } from './world.js';

const f = Math.fround;
const VISIBLE_SHIELDS = 5; // the shield is drawn with an opacity of 0.2 per shield, so 5 and 10 look the same
const SELF = 10;
const HAZARDS = 10;
const PER_HAZARD = 7;
const BANDS = 15;
const BAND = 90;
const TYPES = 4;
const COSTS = 5;
const PINKS = 3;
const PER_PINK = 4;
export const INPUT_SIZE = SELF + 4 * DIRECTIONS + HAZARDS * PER_HAZARD + BANDS * TYPES + COSTS * DIRECTIONS + PINKS * PER_PINK;
const LARGEST_FLOAT = 3.4028234663852886e38;

const clamp = (value, most) => Math.max(0, Math.min(most, value));

export class Features {
  values = new Float32Array(INPUT_SIZE);

  #reach = new Reach();
  #damage = new Damage();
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

    this.#damage.look(world, held);
    const longest = Math.max(...this.#damage.freeSeen);
    for (const free of this.#damage.freeSeen) {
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
    at += BANDS * TYPES;

    const { soon, least, kept, free } = this.#damage;
    const fewest = Math.min(...least);
    for (let d = 0; d < DIRECTIONS; d++) {
      out[at++] = Math.min(10, soon[d]) / 5;
      out[at++] = Math.min(10, least[d]) / 5;
      out[at++] = Math.min(4, least[d] - fewest) / 2;
      out[at++] = Math.min(10, kept[d]) / 5;
      out[at++] = (free[d] - 1) / AHEAD;
    }
    for (const i of this.#nearestPinks(world)) {
      out[at] = 1;
      out[at + 1] = Math.max(-1, Math.min(1, f(f(world.enemyY[i] - world.shipY) / 300)));
      out[at + 2] = firing(world, i) >= 0 ? 1 : 0;
      out[at + 3] = f(f(world.enemyX[i] - world.shipX) / 960) - 1;
      at += PER_PINK;
    }
    return out;
  }

  // The counts behind the last input, as they are before they are cut off.
  get counts() {
    return this.#damage;
  }

  // The pink ships whose lines are nearest to the ship, nearest first; the earlier one when two are as near.
  #nearestPinks(world) {
    const apart = (i) => Math.abs(f(world.enemyY[i] - world.shipY));
    const pinks = [];
    for (let i = 0; i < world.enemies; i++) if (world.enemyType[i] === PINK) pinks.push(i);
    return pinks.sort((a, b) => apart(a) - apart(b)).slice(0, PINKS);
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
      const beam = world.beam(i);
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
