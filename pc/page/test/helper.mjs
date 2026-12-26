// Serves the built site under /pixel-starship/ and opens the page in Chromium, with no flags for WebAssembly: a visitor has none either.

import { createReadStream, existsSync, statSync } from 'node:fs';
import { createServer } from 'node:http';
import { createRequire } from 'node:module';
import { extname, join, normalize, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

// SITE=/some/folder/ takes another build of the site, such as one without music.
export const SITE = process.env.SITE ? `${resolve(process.env.SITE)}/` : fileURLToPath(new URL('../../../web/target/pixel-starship/', import.meta.url));
const SUBPATH = '/pixel-starship/';
const FOLDER = process.env.BROWSER_DIR ?? '/var/lib/cchan-agents/browser';
const CHROMIUM = process.env.CHROMIUM ?? join(FOLDER, 'pw/chromium_headless_shell-1148/chrome-linux/headless_shell');
const TYPES = { '.html': 'text/html', '.js': 'text/javascript', '.css': 'text/css', '.png': 'image/png', '.mp3': 'audio/mpeg',
  '.json': 'application/json', '.wasm': 'application/wasm' };

export async function serve() {
  const server = createServer((request, response) => {
    const { pathname } = new URL(request.url, 'http://localhost');
    let file = pathname.startsWith(SUBPATH) ? join(SITE, normalize(`/${pathname.slice(SUBPATH.length)}`)) : null;
    if (file?.endsWith('/')) file += 'index.html';
    if (!file || !existsSync(file)) {
      response.writeHead(404).end();
      return;
    }
    response.writeHead(200, { 'content-type': TYPES[extname(file)] ?? 'application/octet-stream', 'content-length': statSync(file).size });
    createReadStream(file).pipe(response);
  });
  await new Promise((done) => server.listen(0, '127.0.0.1', done));
  return { url: `http://127.0.0.1:${server.address().port}${SUBPATH}pc-bot/`, close: () => server.close() };
}

export function launch() {
  const { chromium } = createRequire(join(FOLDER, 'x.js'))('playwright-core');
  return chromium.launch({ executablePath: CHROMIUM, args: ['--no-sandbox', '--use-angle=swiftshader', '--enable-unsafe-swiftshader'] });
}

// `clockwork` lets the test make the animation frames: runFrames(count, hz). `paint`: really draw them. `files`: answers instead of the site's files.
export async function open(browser, url, { clockwork = false, paint = false, wait = true, files = {}, ...options } = {}) {
  const context = await browser.newContext({ viewport: { width: 1280, height: 720 }, ...options });
  for (const [pattern, answer] of Object.entries(files)) await context.route(pattern, (route) => route.fulfill(answer));
  const page = await context.newPage();
  page.errors = [];
  page.requests = [];
  page.on('pageerror', (error) => page.errors.push(String(error)));
  page.on('console', (entry) => { if (/^(error|warning)$/.test(entry.type()) && !entry.text().startsWith('The AudioContext was not allowed to start')) page.errors.push(entry.text()); });
  page.on('request', (request) => page.requests.push(request.url()));
  if (clockwork) {
    await page.addInitScript((paint) => {
      // Painting in software is slow, and most tests do not look at the picture. Everything up to these calls still happens.
      if (!paint) for (const name of ['clear', 'drawElements', 'bufferSubData']) WebGLRenderingContext.prototype[name] = () => {};
      let callbacks = [];
      let time = 0;
      window.requestAnimationFrame = (callback) => callbacks.push(callback);
      window.runFrames = (count, hz = 60) => {
        for (let i = 0; i < count; i++) {
          time += 1000 / hz;
          const due = callbacks;
          callbacks = [];
          for (const callback of due) callback(time);
        }
      };
    }, paint);
  }
  await page.goto(url);
  if (wait) {
    await page.waitForFunction(() => window.pcStarshipBot || document.getElementById('cover-title').textContent.startsWith('The game could'), null,
      { polling: 50, timeout: 30000 }).catch(() => {});
    if (!await page.evaluate(() => !!window.pcStarshipBot)) throw new Error(`The page did not start: ${page.errors.join('; ')}`);
  }
  return page;
}
