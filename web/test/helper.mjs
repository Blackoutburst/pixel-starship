// Serves the built game from a subpath and opens it in Chromium. The page's animation frames can be driven by the test
// ("virtual" time), so minutes of play take seconds and any refresh rate can be tried.

import { createReadStream, existsSync } from 'node:fs';
import { createServer } from 'node:http';
import { createRequire } from 'node:module';
import { extname, join, normalize } from 'node:path';
import { fileURLToPath } from 'node:url';

export const SITE = fileURLToPath(new URL('../target/pixel-starship/', import.meta.url));
export const SUBPATH = '/pixel-starship/';

const BROWSER_DIR = process.env.BROWSER_DIR ?? '/var/lib/cchan-agents/browser';
const CHROMIUM = process.env.CHROMIUM
  ?? join(BROWSER_DIR, 'pw/chromium_headless_shell-1148/chrome-linux/headless_shell');
const TYPES = { '.html': 'text/html', '.js': 'text/javascript', '.css': 'text/css', '.png': 'image/png', '.mp3': 'audio/mpeg' };

export async function serve() {
  const server = createServer((request, response) => {
    const { pathname } = new URL(request.url, 'http://localhost');
    let file = pathname.startsWith(SUBPATH) ? join(SITE, normalize('/' + pathname.slice(SUBPATH.length))) : null;
    if (file?.endsWith('/')) file += 'index.html';
    if (!file || !existsSync(file)) {
      response.writeHead(404).end();
      return;
    }
    response.writeHead(200, { 'content-type': TYPES[extname(file)] ?? 'application/octet-stream' });
    createReadStream(file).pipe(response);
  });
  await new Promise((done) => server.listen(0, '127.0.0.1', done));
  return { url: `http://127.0.0.1:${server.address().port}${SUBPATH}`, close: () => server.close() };
}

export function launch() {
  const { chromium } = createRequire(join(BROWSER_DIR, 'x.js'))('playwright-core');
  return chromium.launch({
    executablePath: CHROMIUM,
    args: ['--no-sandbox', '--use-angle=swiftshader', '--enable-unsafe-swiftshader'],
  });
}

// Runs in the page before the game: a repeatable Math.random, and animation frames only when the test asks for them.
function takeOver({ seed, hz }) {
  let state = seed;
  Math.random = () => {
    state = (state * 1664525 + 1013904223) % 4294967296;
    return state / 4294967296;
  };
  if (!hz) return;
  // Software rendering is slow, so only the last frame of each runFrames() is really drawn.
  let drawing = true;
  const { drawElements } = WebGLRenderingContext.prototype;
  WebGLRenderingContext.prototype.drawElements = function (...args) {
    if (drawing) drawElements.apply(this, args);
  };
  let callbacks = [];
  let frames = 0;
  window.requestAnimationFrame = (callback) => callbacks.push(callback);
  window.runFrames = (count) => {
    for (let i = 0; i < count; i++) {
      frames++;
      drawing = i === count - 1;
      const due = callbacks;
      callbacks = [];
      for (const callback of due) callback(frames * 1000 / hz);
    }
  };
}

/**
 * @param files the game's saved files, e.g. { score: '0 5000 10 0.0' }
 * @param hz screen refresh rate for virtual time; null for the browser's own animation frames
 * @param date what day the page believes it is
 */
export async function open(browser, url, { files = {}, hz = 60, seed = 1, date = null, context: options = {} } = {}) {
  const context = await browser.newContext({ viewport: { width: 960, height: 540 }, ...options });
  const page = await context.newPage();
  const errors = [];
  const requests = [];
  page.on('pageerror', (error) => errors.push(String(error)));
  page.on('console', (entry) => {
    if (entry.type() === 'error') errors.push(entry.text());
  });
  page.on('request', (request) => requests.push(request.url()));
  if (date) await page.clock.setFixedTime(new Date(date));
  await page.addInitScript(takeOver, { seed, hz });
  await page.addInitScript((saved) => {
    if (sessionStorage.filled) return; // keep what the game saved when the page is reloaded
    sessionStorage.filled = 'yes';
    for (const [name, content] of Object.entries(saved)) localStorage.setItem(`pixel-starship/${name}`, content);
  }, files);
  await page.goto(url);
  // Not on animation frames, which stand still in virtual time.
  await page.waitForFunction(() => window.pixelStarship, null, { polling: 50, timeout: 15000 }).catch(() => {
    throw new Error(`The game did not start: ${errors.join('; ')}`);
  });
  return new Game(page, context, hz, errors, requests);
}

export class Game {
  constructor(page, context, hz, errors, requests) {
    Object.assign(this, { page, context, hz, errors, requests });
  }

  state() {
    return this.page.evaluate(() => window.pixelStarship.state());
  }

  // Virtual time only.
  run(seconds) {
    return this.frames(Math.round(seconds * this.hz));
  }

  frames(count) {
    return this.page.evaluate((n) => window.runFrames(n), count);
  }

  // A place in the game's own 1920x1080 coordinates, as window coordinates.
  async at(x, y) {
    const box = await this.page.locator('#screen').boundingBox();
    return [box.x + x * box.width / 1920, box.y + y * box.height / 1080];
  }

  async click(x, y) {
    await this.page.mouse.move(...await this.at(x, y));
    await this.page.mouse.down();
    await this.page.mouse.up();
    // Buttons ignore the first 5 frames after they appear.
    if (this.hz) await this.frames(Math.ceil(this.hz / 60 * 10));
  }

  async play() {
    await this.frames(Math.ceil(this.hz / 60 * 10));
    await this.click(...BUTTONS.play);
  }

  close() {
    return this.context.close();
  }
}

// The middle of each button, from the positions in ButtonManager.java at 1920x1080.
export const BUTTONS = {
  play: [960, 220],
  option: [960, 540],
  exit: [960, 860],
  credit: [240, 1000],
  shop: [1840, 540],
  // options
  quality: [640, 540],
  sound: [1280, 540],
  optionsBack: [960, 860],
  creditsBack: [160, 1000],
  // shop
  shopBack: [1600, 920],
  visual: [1600, 680],
  upgrade: [1600, 440],
  // run
  pause: [80, 80],
  continue: [960, 540],
  pauseExit: [960, 860],
  restart: [960, 540],
  deadExit: [960, 860],
};
