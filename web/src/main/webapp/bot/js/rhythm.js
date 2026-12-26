// Remembers what was on the screen, to know when each enemy ship on it fires next, as a player who watches them does.
// It is only ever given a World, look after look; the game's own timers are never read. (rl.Rhythm in the training.)
//
// A ship slides in from the right until it is wholly on the screen, stays there, and from then on fires in a fixed rhythm.
// One that comes back after it was shot down fires in the first frame in which it stands, one that is new in the game a
// whole rhythm later. While it slides in the two look the same: then the earliest possible shot is taken.

import { firing, HEIGHT, PINK, WIDTH } from './world.js';

const f = Math.fround;

// Frames from one shot to the next, by type; for pink from the start of a beam to the next.
export const EVERY = [101, 71, 51, 301];
// Shots in a row in one beam.
const BEAM = 101;
export const SIZE = 135;
// Seen from the enemy's place, where the corner of a shot is when it is fired.
export const MUZZLE_X = SIZE / 2 - 30;
export const MUZZLE_Y = SIZE / 2 - 6;
// Where an enemy stands (the camera then moves on by one frame's flight before the picture is seen).
const STAND = WIDTH - SIZE;
// Pixels down in each frame: -1, 0, 1, or this after only one look.
const UNKNOWN = 2;
// Frames since the rhythm began: this while it slides in or when it is not known.
const NEVER = -1;
// It has slid in exactly to its place and stands from the next frame on.
const ABOUT = -2;

export const turned = (y, turn) => (f(y + SIZE) > HEIGHT ? -1 : y < 0 ? 1 : turn);

// In how many frames an enemy that slides in stands at its place, 0 when it does already.
function stands(x, speed) {
  if (x <= f(f(STAND - speed) + 0.5)) return 0;
  return x < STAND ? 1 : Math.trunc(f(f(x - STAND) / speed)) + 2;
}

// How many frames ago this enemy fired, when that was after the last look; otherwise NEVER.
function fired(world, enemy, turn, frames) {
  if (stands(world.enemyX[enemy], world.speed) > 0) return NEVER;
  const type = world.enemyType[enemy];
  for (let i = 0; i < world.hazards; i++) {
    if (!world.shot[i] || world.beam(i) || world.x[i] < WIDTH / 2) continue;
    const flown = f(f(STAND + MUZZLE_X - world.x[i]) / -world.vx[i]);
    const n = Math.round(flown);
    if (n < 1 || n > frames || Math.abs(f(flown - n)) > f(0.1)) continue;
    const left = f(f(f(f(world.y[i] - f(world.vy[i] * n)) - MUZZLE_Y) - world.enemyY[enemy])
      + (turn === UNKNOWN ? 0 : turn * (n - 1)));
    let apart = Math.abs(left);
    const fan = f(world.vx[i] + world.speed) > f(-13.9) || Math.abs(world.vy[i]) > f(0.1);
    if (type === 1) apart = Math.min(apart, Math.abs(f(apart - SIZE * 3 / 8)));
    if (apart < f(0.6) && (type === 0 || !fan)) return n - 1;
  }
  return NEVER;
}

export class Rhythm {
  #score = 0;
  #seen = []; // the enemies of the last look: x, y, type, turn, since

  // The next look at the screen. Writes what is known about the next shots into the world.
  see(world) {
    const frames = world.score - this.#score;
    const before = frames <= 0 || frames > 60 ? [] : this.#seen;
    const used = new Set();
    const seen = [];
    for (let i = 0; i < world.enemies; i++) {
      const enemy = { x: world.enemyX[i], y: world.enemyY[i], type: world.enemyType[i], turn: UNKNOWN, since: NEVER };
      for (const old of before) {
        if (used.has(old) || old.type !== enemy.type) continue;
        const x = Math.max(f(old.x - f(world.speed * frames)), f(STAND - world.speed));
        if (Math.abs(f(x - enemy.x)) > 3) continue;
        if (this.#follow(old, enemy, frames, world.speed)) {
          used.add(old);
          break;
        }
      }
      // A shot that has just left it says it exactly.
      const shot = enemy.type === PINK ? NEVER : fired(world, i, enemy.turn, frames);
      if (shot >= 0) {
        enemy.since = shot;
      } else if (enemy.type === PINK && enemy.since >= 1 && enemy.since <= frames && firing(world, i) >= 0) {
        enemy.since += EVERY[PINK] - BEAM; // it came back with a full timer: the beam began as soon as it stood
      }
      seen.push(enemy);
    }
    this.#score = world.score;
    this.#seen = seen;
    seen.forEach((enemy, i) => this.#write(world, enemy, i));
  }

  // Can the old one have moved to where this one is now?
  #follow(old, enemy, frames, speed) {
    for (let start = -1; start <= 1; start++) {
      if (old.turn !== UNKNOWN && old.turn !== start) continue;
      let moved = 0;
      let turn = start;
      for (let i = 0; i < frames && turn !== 0; i++) {
        moved += turn;
        turn = turned(f(old.y + moved), turn);
      }
      if (Math.abs(f(f(old.y + moved) - enemy.y)) < f(0.2)) {
        enemy.turn = turn;
        enemy.since = this.#since(old, frames, speed);
        return true;
      }
    }
    return false;
  }

  #since(old, frames, speed) {
    if (old.since >= 0) return (old.since + frames) % EVERY[old.type];
    const until = old.since === ABOUT ? 1 : stands(old.x, speed);
    // Its first frame at its place counts already.
    if (until === 0 || until > frames + 1) return NEVER;
    return until === frames + 1 ? ABOUT : frames - until + 1;
  }

  #write(world, { x, type, turn, since }, i) {
    const until = stands(x, world.speed);
    world.enemyTurn[i] = turn === UNKNOWN ? 0 : turn;
    world.enemyBeam[i] = type === PINK ? BEAM : 0;
    if (until > 0 || since === ABOUT) {
      world.enemyNext[i] = Math.max(1, until);
    } else if (since < 0) {
      world.enemyNext[i] = 0;
    } else if (type === PINK) {
      world.enemyNext[i] = Math.max(1, EVERY[PINK] - BEAM + 1 - since);
      world.enemyBeam[i] = Math.min(BEAM, EVERY[PINK] - since);
    } else {
      world.enemyNext[i] = EVERY[type] - since;
    }
  }
}
