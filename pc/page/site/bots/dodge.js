// A simple bot written by hand, for as long as there is no trained one. It tries each direction for a while in its head, counts what would hit the ship
// on the way, and takes the cheapest. It fires all the time. See ../../README.md for how a bot is put in.

import { FIELDS, KEYS } from '../js/run.js';

const [ROCK, SNIPER, POWER_UP, GOLD_POWER, ULTIMATE_POWER, X_POINT, POWER_DOWN, SHIP, ENEMY_SHOT, GIANT_SHOT] = [0, 3, 4, 5, 6, 11, 12, 13, 16, 17];
const [WIDTH, HEIGHT, SIZE] = [1920, 1080, 90];
// Only the middle of the ship can be hit. A little more than that, for what the bot does not know.
const [HIT_FROM, HIT_TO] = [22.5 - 5, 67.5 + 5];
// From here on the giant ship is behind and the lasers are at the top and the bottom. A little early, to be away in time.
const WALLS_FROM = 49500;
const STEP = 3; // frames
const HOLDS = [9, 21, 60]; // for how long a direction is kept
const LAST = 60;
// Where the giant ship's four beams start: BackShip.java:87-98.
const BEAMS_X = 213 - 25;
const BEAMS_Y = [135, 400, 680, 940];
const WORTH = { 4: 60, 5: 200, 6: 200, 7: 60, 8: 150, 9: 200, 10: 8, 11: 30 };

export default function create() {
  return { choose };
}

function choose(view) {
  const { things, count } = view;
  const dangers = [];
  const wanted = [];
  const targets = [];
  let [shipX, shipY] = [900, 495];
  for (let i = 0; i < count * FIELDS; i += FIELDS) {
    const kind = things[i];
    const thing = { kind, x: things[i + 1], y: things[i + 2], w: things[i + 3], h: things[i + 4], hits: things[i + 5], dx: things[i + 6], dy: things[i + 7],
      slackX: Math.abs(things[i + 6]) * STEP / 2, slackY: Math.abs(things[i + 7]) * STEP / 2, met: 0 };
    if (kind === SHIP) [shipX, shipY] = [thing.x, thing.y];
    else if (kind === ROCK || kind === ENEMY_SHOT || kind === GIANT_SHOT || kind === POWER_DOWN) dangers.push(thing);
    else if (kind >= POWER_UP && kind <= X_POINT) wanted.push(thing);
    if (kind === ROCK || (kind > ROCK && kind <= SNIPER)) targets.push(thing);
  }
  const walls = view.distance + shipX > WALLS_FROM;
  let best = 0;
  let lowest = Infinity;
  for (let dy = -1; dy <= 1; dy++) {
    for (let dx = -1; dx <= 1; dx++) {
      for (const hold of dx || dy ? HOLDS : [LAST]) {
        const cost = way(view, shipX, shipY, dx * 10, dy * 10, hold, dangers, wanted, targets, walls, lowest);
        if (cost < lowest) {
          lowest = cost;
          best = (dy < 0 ? KEYS.UP : dy > 0 ? KEYS.DOWN : 0) | (dx < 0 ? KEYS.LEFT : dx > 0 ? KEYS.RIGHT : 0);
        }
      }
    }
  }
  return best | KEYS.FIRE;
}

// How good a way is: one direction held for some frames, then staying there. This is nearly all of the bot's time, so it makes no new objects.
let ways = 0;
function way(view, x, y, dx, dy, hold, dangers, wanted, targets, walls, lowest) {
  const left = walls ? 250 : 0;
  const right = walls ? 1750 : WIDTH - SIZE;
  const top = walls ? 62 : 0;
  const bottom = walls ? 1018 - SIZE : HEIGHT - SIZE;
  const number = ++ways; // marks what this way has already met
  let cost = 0;
  for (let t = STEP; t <= LAST; t += STEP) {
    if (t <= hold) {
      x = Math.max(Math.min(x, left), Math.min(Math.max(x, right), x + dx * STEP));
      y += dy * STEP;
      if (walls && (y < top || y > bottom)) cost += 5000 / t;
      if (walls && x < left) cost += 3000 / t;
      y = Math.max(0, Math.min(HEIGHT - SIZE, y));
    }
    for (let i = 0; i < dangers.length; i++) {
      const thing = dangers[i];
      if (thing.met === number) continue;
      const thingX = thing.x + thing.dx * t;
      const thingY = thing.y + thing.dy * t;
      if (thing.kind === POWER_DOWN) {
        if (x + SIZE > thingX && x < thingX + thing.w && y + SIZE > thingY && y < thingY + thing.h) {
          thing.met = number;
          cost += 400;
        }
        continue;
      }
      // Between two steps things move too: that is the slack.
      if (x + HIT_TO > thingX - thing.slackX && x + HIT_FROM < thingX + thing.w + thing.slackX
        && y + HIT_TO > thingY - thing.slackY && y + HIT_FROM < thingY + thing.h + thing.slackY) {
        thing.met = number;
        cost += (view.shield ? 700 : 3000) * (1 + 6 / t);
      }
    }
    for (let i = 0; i < wanted.length; i++) {
      const thing = wanted[i];
      if (thing.met === number) continue;
      const thingX = thing.x + thing.dx * t;
      if (x + SIZE - 5 > thingX && x + 5 < thingX + thing.w && y + SIZE - 5 > thing.y && y + 5 < thing.y + thing.h) {
        thing.met = number;
        cost -= worth(view, thing.kind) * (1 - t / 400);
      }
    }
    if (cost > lowest + 1500) return cost;
  }
  if (view.cross === 2) cost += beams(view, x, y);
  // Where it ends: where there is time to react, near what it wants, and where its shots hit something.
  cost += Math.abs(x - 560) * 0.02 + Math.abs(y - 495) * 0.02;
  for (let i = 0; i < wanted.length; i++) {
    const thing = wanted[i];
    if (thing.x > x) cost += Math.min(400, Math.abs(thing.y + thing.h / 2 - y - SIZE / 2)) * worth(view, thing.kind) * 0.0025;
  }
  let nearest = 400;
  for (let i = 0; i < targets.length; i++) {
    const thing = targets[i];
    if (thing.x > x + SIZE) nearest = Math.min(nearest, Math.abs(thing.y + thing.h / 2 - y - SIZE / 2) + (thing.kind === ROCK ? 80 : 0));
  }
  return cost + nearest * 0.08;
}

function worth(view, kind) {
  if (kind === POWER_UP && view.power >= 5) return 0;
  if (kind === GOLD_POWER && view.power >= 6) return 0;
  if (kind === ULTIMATE_POWER && (view.power < 6 || view.power === 7)) return 0;
  if (kind === 7 && view.shield >= 3) return 0;
  if (kind === 8 && view.shield >= 5) return 0;
  return WORTH[kind];
}

// The beams go through the red cross and on. The middle of the ship should be well off all four lines.
function beams(view, x, y) {
  let cost = 0;
  for (const from of BEAMS_Y) {
    const [toX, toY] = [view.crossX + SIZE / 2 - BEAMS_X, view.crossY + SIZE / 2 - from];
    const [atX, atY] = [x + SIZE / 2 - BEAMS_X, y + SIZE / 2 - from];
    const away = Math.abs(toX * atY - toY * atX) / Math.hypot(toX, toY);
    if (away < 75) cost += 2000 + (75 - away) * 20;
  }
  return cost;
}
