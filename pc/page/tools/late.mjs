// How long the trained bot needs late in a run, in Chromium. The recorded run is played again with its keys, without the bot, to shortly before its end;
// from there the bot chooses itself (and must choose what was recorded, so it is the real thing).
//   node tools/late.mjs [first frame to measure]      about a minute, more on a busy computer
// First each part alone, then the page as a visitor has it: real time, really painted, at 64x.

import { readFileSync } from 'node:fs';
import os from 'node:os';
import { launch, open, serve } from '../test/helper.mjs';
import { PAGE } from '../test/node-game.mjs';

const recording = JSON.parse(readFileSync(`${PAGE}best-run.json`, 'utf8'));
// The bot always begins with "stay" (key 32: only fire), so it takes over where that was held.
const held = recording.keys.flatMap((key, i, all) => (i % 2 ? [] : Array(all[i + 1]).fill(key)));
let from = Math.floor(Number(process.argv[2] ?? recording.frames - 1800) / 6) * 6;
while (held[from] !== 32) from -= 6;
// How much of one processor core this computer gives a busy program now: 1 when nothing else runs.
const share = () => {
  const [begin, used] = [performance.now(), process.cpuUsage()];
  while (performance.now() - begin < 1000);
  return (process.cpuUsage(used).user / 1000 / (performance.now() - begin)).toFixed(2);
};
const server = await serve();
const browser = await launch();
console.log(`${os.cpus()[0]?.model ?? os.arch()}, ${os.availableParallelism()} threads, load ${os.loadavg().map((l) => l.toFixed(1))}, share of a core ${share()}, Chromium ${browser.version()}`);

const parts = await open(browser, server.url, { clockwork: true });
console.log(await parts.evaluate(async ({ recording, from }) => {
  const { game } = window.pcStarshipBot;
  const at = (name) => new URL(`pc-bot/${name}`, document.baseURI);
  const { RecordedKeys, View } = await import(at('js/run.js'));
  const { default: create } = await import(at('bots/trained.js'));
  const settings = await fetch(at('bots/trained.json')).then((response) => response.json());
  const times = { choice: [], frame: [], drawn: [], view: [] };
  const time = (name, what) => {
    const begin = performance.now();
    const result = what();
    times[name].push(performance.now() - begin);
    return result;
  };
  const bot = create(settings, game);
  const keys = new RecordedKeys(recording.keys);
  const view = new View();
  game.start(recording.seed, 0);
  let things = 0;
  let checked = 0;
  for (let frame = 0; frame < recording.frames - 1; frame++) {
    const pressed = keys.next();
    if (frame >= from && frame % 6 === 0) {
      time('view', () => view.read(game));
      things = Math.max(things, view.count);
      const mine = time('choice', () => bot.choose());
      if (mine !== pressed) return `Frame ${frame}: it pressed ${mine}, recorded ${pressed}`;
      checked++;
    }
    if (frame < from) game.frame(pressed, false);
    else time(frame % 2 ? 'drawn' : 'frame', () => game.frame(pressed, frame % 2 === 1));
  }
  const say = (name) => {
    const list = times[name].sort((a, b) => a - b);
    const part = (p) => list[Math.floor((list.length - 1) * p)].toFixed(1);
    return `mean ${(list.reduce((a, b) => a + b, 0) / list.length).toFixed(2)} ms, middle ${part(0.5)}, 95% under ${part(0.95)}, most ${part(1)} (${list.length} times)`;
  };
  return [`Frames ${from} to ${recording.frames} of seed ${recording.seed}, up to ${things} things on the screen; ${checked} choices as recorded`,
    `one choice (every 6 frames):          ${say('choice')}`, `collecting the page's view (every 6): ${say('view')}`,
    `one frame of the game, not drawn:     ${say('frame')}`, `one frame with its list of rectangles: ${say('drawn')}`].join('\n');
}, { recording, from }));
await parts.context().close();

// The same place in the page itself. The bot's file is wrapped: until there it repeats what was recorded, then the real one chooses.
const wrapped = { '**/bots/trained.js': { contentType: 'text/javascript', body: `import create from './trained.js?itself';
  import { RecordedKeys } from '../js/run.js';
  const recording = await fetch(new URL('../best-run.json', import.meta.url)).then((r) => r.json());
  export default (settings, game) => {
    const keys = new RecordedKeys(recording.keys);
    let bot = null;
    let frame = 0;
    return { choose() {
      let held;
      for (let i = 0; i < 6; i++) { const key = keys.next(); if (i === 0) held = key; }
      if (frame >= ${from}) { bot ??= create(settings, game); held = bot.choose(); }
      frame += 6;
      return held;
    } };
  };` } };
const page = await open(browser, server.url, { paint: true, files: wrapped, viewport: { width: 1280, height: 800 } });
await page.locator('[data-speed="64"]').click();
await page.evaluate((seed) => window.pcStarshipBot.begin({ seed }), recording.seed);
await page.waitForFunction((n) => window.pcStarshipBot.state().frames >= n, from, { timeout: 900000, polling: 20 });
const real = page.evaluate(() => new Promise((done) => {
  const [begin, first] = [performance.now(), window.pcStarshipBot.state().frames];
  const gaps = [];
  const notes = new Set();
  let last = begin;
  requestAnimationFrame(function look(now) {
    gaps.push(performance.now() - last);
    last = performance.now();
    notes.add(document.getElementById('note').textContent);
    const { over, frames, score } = window.pcStarshipBot.state();
    if (!over) requestAnimationFrame(look);
    else {
      gaps.sort((a, b) => a - b);
      const seconds = (last - begin) / 1000;
      done(`${((frames - first) / seconds / 60).toFixed(1)}x over ${seconds.toFixed(1)} s, ${(gaps.length / seconds).toFixed(1)} pictures a second, the longest wait ${gaps.at(-1).toFixed(0)} ms; `
        + `ended with ${score} points in ${frames} frames; note: ${[...notes].join(' / ')}`);
    }
  });
}));
console.log(`the page at 64x from there, painted in software: ${await real}`);
const before = performance.now();
await page.locator('#restart').click();
console.log(`a click on Restart was answered after ${(performance.now() - before).toFixed(0)} ms; errors: ${page.errors.join() || 'none'}`);
console.log(`share of a core ${share()}`);
await browser.close();
server.close();
