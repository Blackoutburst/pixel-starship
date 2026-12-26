// What can be seen on the screen, in the game's 1920x1080 pixels with (0, 0) at the top left, for the bot. Nothing
// outside the screen is ever kept. All numbers are 32-bit, as in training (rl.World there).

const f = Math.fround;

export const WIDTH = 1920;
export const HEIGHT = 1080;
// The ship is 135x135. Only the middle half of it can be hit.
export const SHIP = 135;
export const HIT_FROM = SHIP / 4;
export const HIT_TO = SHIP * 3 / 4;
// Pixels per frame with a key held.
export const MOVE = 10;
const MOST = 2048;
// The type of the enemy that fires a beam.
export const PINK = 3;
// The middle of a pink ship, seen from its place: it is 135x135. Its beam starts there.
const PINK_MIDDLE = 135 / 2;

// The newest shot of this pink ship's beam when it is still at the ship, otherwise -1.
export function firing(world, enemy) {
  const middle = f(world.enemyX[enemy] + PINK_MIDDLE);
  let newest = -1;
  for (let i = 0; i < world.hazards; i++) {
    if (world.beam(i)
        && Math.abs(f(f(f(world.y[i] + world.h[i] / 2) - world.enemyY[enemy]) - PINK_MIDDLE)) < 10
        && f(world.x[i] + world.w[i] / 2) > f(middle + f(1.5 * world.vx[i]))
        && (newest < 0 || world.x[i] > world.x[newest])) newest = i;
  }
  return newest;
}

export class World {
  hazards = 0;
  x = new Float32Array(MOST);
  y = new Float32Array(MOST);
  w = new Float32Array(MOST);
  h = new Float32Array(MOST);
  vx = new Float32Array(MOST);
  vy = new Float32Array(MOST);
  shot = new Uint8Array(MOST);

  // Enemy ships. They cannot be crashed into; they only shoot.
  enemies = 0;
  enemyX = new Float32Array(MOST);
  enemyY = new Float32Array(MOST);
  enemyType = new Uint8Array(MOST);

  // Not from the game but from Rhythm, which has only watched the screens before this one. In how many frames an enemy can
  // fire next at the earliest (1: in the next one), 0 when that is not known; shots of a pink ship's beam from then on;
  // pixels down in each frame.
  enemyNext = new Int32Array(MOST);
  enemyBeam = new Int32Array(MOST);
  enemyTurn = new Int32Array(MOST);

  // The middle of the shield pickup, or null.
  item = null;
  shipX = 0;
  shipY = 0;
  shield = 0;
  speed = 0;
  // Frames since the run began: it tells Rhythm how long ago the last look was.
  score = 0;

  // A pink ship's shot: its beam flies half as fast again as other shots.
  beam(i) {
    return this.shot[i] === 1 && f(this.vx[i] + this.speed) < -15;
  }

  // The four below are what the game calls (web.bot.Eyes).

  // Comes first, so it starts a new look.
  ship(x, y, shield, speed) {
    this.hazards = 0;
    this.enemies = 0;
    this.item = null;
    this.shipX = f(x);
    this.shipY = f(y);
    this.shield = shield;
    this.speed = f(speed);
  }

  hazard(x, y, w, h, vx, vy, shot) {
    [x, y, w, h] = [f(x), f(y), f(w), f(h)];
    if (x >= WIDTH || f(x + w) <= 0 || y >= HEIGHT || f(y + h) <= 0) return;
    this.add(x, y, w, h, vx, vy, shot ? 1 : 0);
  }

  // Also for what is not on the screen: damage.js puts the shots that are still to come into a world of its own.
  add(x, y, w, h, vx, vy, shot) {
    if (this.hazards === MOST) return;
    const i = this.hazards++;
    this.x[i] = x;
    this.y[i] = y;
    this.w[i] = w;
    this.h[i] = h;
    this.vx[i] = vx;
    this.vy[i] = vy;
    this.shot[i] = shot;
  }

  enemy(x, y, type) {
    if (f(x) >= WIDTH || this.enemies === MOST) return;
    const i = this.enemies++;
    this.enemyX[i] = x;
    this.enemyY[i] = y;
    this.enemyType[i] = type;
    this.enemyNext[i] = 0;
    this.enemyBeam[i] = 0;
    this.enemyTurn[i] = 0;
  }

  pickup(x, y, width, height) {
    if (f(x) < WIDTH) this.item = { x: f(f(x) + width / 2), y: f(y + height / 2) };
  }
}
