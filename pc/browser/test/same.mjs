// Plays traces of the training build in the browser build and compares every frame. In Chromium, and with --node in Node.
//
//   node browser/test/same.mjs [--node] trace...

import { createServer } from 'node:http';
import { readFileSync } from 'node:fs';
import { createRequire } from 'node:module';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';

const built = join(dirname(fileURLToPath(import.meta.url)), '../../target/browser');

// Runs in the page. Returns the first frame that differs, or how fast it was.
export async function replay(from, text) {
  const { load } = await import(`${from}/wasm-gc-module-runtime.min.js`);
  const game = (await load(`${from}/game.wasm`)).exports;
  const lines = text.trim().split('\n');
  const hash = () => (((BigInt(game.hashHigh()) & 0xffffffffn) << 32n) | (BigInt(game.hashLow()) & 0xffffffffn)).toString(16);
  game.start(Number(lines[0]));
  for (let i = 1; i < lines.length; i++) {
    const [keys, expected] = lines[i].split(' ');
    if (i > 1) game.help(Number(keys)), game.frame(Number(keys));
    if (hash() !== expected) return { differs: i - 1, score: game.score() };
  }
  const score = game.score();
  // Once more without comparing, for the speed.
  const keys = lines.slice(2).map((line) => Number(line.split(' ')[0]));
  game.start(Number(lines[0]));
  const begin = performance.now();
  for (const held of keys) game.help(held), game.frame(held);
  return { frames: keys.length, score, perSecond: Math.round(keys.length / (performance.now() - begin) * 1000) };
}

const files = process.argv.slice(2).filter((name) => name !== '--node');
const texts = files.map((name) => [name, readFileSync(name, 'utf8')]);
let run = (text) => replay(built, text);
let close = () => {};
if (!process.argv.includes('--node')) {
  const folder = process.env.BROWSER_DIR ?? '/var/lib/cchan-agents/browser';
  const { chromium } = createRequire(join(folder, 'x.js'))('playwright-core');
  const server = createServer((request, response) => {
    const name = request.url.slice(1);
    const known = { 'game.wasm': 'application/wasm', 'wasm-gc-module-runtime.min.js': 'text/javascript' }[name];
    response.setHeader('content-type', known ?? 'text/html');
    response.end(known ? readFileSync(join(built, name)) : '<!doctype html><title>Extra</title>');
  });
  await new Promise((resolve) => server.listen(0, '127.0.0.1', resolve));
  const browser = await chromium.launch({
    executablePath: process.env.CHROMIUM ?? join(folder, 'pw/chromium_headless_shell-1148/chrome-linux/headless_shell'),
    // The module needs WebAssembly GC and the final form of its exceptions. Chromium has the second without a flag since version 137; this one is older.
    args: ['--js-flags=--experimental-wasm-exnref'],
    timeout: 300_000, // only for a browser that hangs; on a busy computer the usual 30 seconds can be too short
  });
  const page = await browser.newPage();
  page.setDefaultTimeout(300_000);
  await page.goto(`http://127.0.0.1:${server.address().port}/`);
  console.log(`Chromium ${browser.version()}`);
  await page.addScriptTag({ content: `window.replay = ${replay}` });
  run = (text) => page.evaluate((t) => window.replay('', t), text);
  close = async () => {
    await browser.close();
    server.close();
  };
}
for (const [name, text] of texts) {
  const result = await run(text);
  if ('differs' in result) {
    console.error(`${name}: frame ${result.differs} differs, score ${result.score}`);
    process.exitCode = 1;
  } else {
    console.log(`${name}: same after every one of ${result.frames} frames, score ${result.score}, ${result.perSecond} frames/s`);
  }
}
await close();
