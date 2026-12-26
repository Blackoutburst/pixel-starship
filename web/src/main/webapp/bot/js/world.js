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

  // The middle of the shield pickup, or null.
  item = null;
  shipX = 0;
  shipY = 0;
  shield = 0;
  speed = 0;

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
    if (this.hazards === MOST || x >= WIDTH || f(x + w) <= 0 || y >= HEIGHT || f(y + h) <= 0) return;
    const i = this.hazards++;
    this.x[i] = x;
    this.y[i] = y;
    this.w[i] = w;
    this.h[i] = h;
    this.vx[i] = vx;
    this.vy[i] = vy;
    this.shot[i] = shot ? 1 : 0;
  }

  enemy(x, y, type) {
    if (f(x) >= WIDTH || this.enemies === MOST) return;
    const i = this.enemies++;
    this.enemyX[i] = x;
    this.enemyY[i] = y;
    this.enemyType[i] = type;
  }

  pickup(x, y, width, height) {
    if (f(x) < WIDTH) this.item = { x: f(f(x) + width / 2), y: f(y + height / 2) };
  }
}
