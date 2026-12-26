// How long a frame takes with the screen full of shots, as very late in a run. To get there in a minute the ship stays where it is, gets shields and
// ultimate power for nothing, and points for as many waves of enemies as asked for. The bot thinks as always, but its keys are not used.
//   node tools/measure.mjs [thousands of points: 6 enemies each, most of them still ahead]

import os from 'node:os';
import { launch, open, serve } from '../test/helper.mjs';

const points = Number(process.argv[2] ?? 200);
// How much of one processor core this computer gives a busy program now: 1 when nothing else runs.
const share = () => {
  const [begin, used] = [performance.now(), process.cpuUsage()];
  while (performance.now() - begin < 1500);
  return (process.cpuUsage(used).user / 1000 / (performance.now() - begin)).toFixed(2);
};
const server = await serve();
const browser = await launch();
const page = await open(browser, server.url, { clockwork: true, paint: true, viewport: { width: 1280, height: 800 } });
console.log(`${os.cpus()[0]?.model ?? os.arch()}, ${os.cpus().length} threads, load ${os.loadavg().map((l) => l.toFixed(1))}, share of a core ${share()}`);
console.log(await page.evaluate(async (thousands) => {
  const count = 3940; // just before the giant ship fires for the first time
  const { game, screen } = window.pcStarshipBot;
  const { BotKeys } = await import(new URL('pc-bot/js/run.js', document.baseURI));
  const { default: create } = await import(new URL('pc-bot/bots/dodge.js', document.baseURI));
  const keys = new BotKeys(game, { create, settings: null, every: 4, delay: 0 });
  game.start(7, 0);
  let frame = 0;
  const step = (draw) => {
    keys.next();
    game.help(128 | (frame > 1500 ? 256 : 0) | (frame > 2000 && frame <= 2000 + thousands / 5 ? 512 : 0));
    frame++;
    if (!game.frame(32, draw)) throw new Error('The ship died.');
  };
  while (frame < count) step(false);
  const gl = document.getElementById('screen').getContext('webgl');
  const times = { game: [], paint: [] };
  let [shots, rectangles, painted] = [0, 0, 0];
  let area = 0;
  const { quad } = window.pcPage;
  window.pcPage.quad = (...all) => { // how much there is to paint, in whole screens
    const [, , , x0, y0, x1, y1, x2, y2] = all;
    area += Math.hypot(x1 - x0, y1 - y0) * Math.hypot(x2 - x1, y2 - y1) / 1920 / 1080;
    quad(...all);
  };
  for (let i = 0; i < 150; i++) {
    area = 0;
    const a = performance.now();
    screen.begin();
    step(true);
    const b = performance.now();
    screen.redraw();
    gl.readPixels(0, 0, 1, 1, gl.RGBA, gl.UNSIGNED_BYTE, new Uint8Array(4)); // waits until it is really painted
    const c = performance.now();
    times.game.push(b - a);
    times.paint.push(c - b);
    let now = 0;
    const numbers = game.look();
    for (let at = 0; at < numbers; at += 8) if (game.thing(at) >= 15) now++;
    shots = Math.max(shots, now);
    rectangles = Math.max(rectangles, screen.quads);
    painted = Math.max(painted, area);
  }
  const at = (list, part) => list.sort((x, y) => x - y)[Math.floor(list.length * part)].toFixed(2);
  const canvas = document.getElementById('screen');
  return `frame ${count}, score ${game.score()}: up to ${shots} shots and ${rectangles} rectangles on the screen, ${painted.toFixed(1)} screens full to paint, picture ${canvas.width}x${canvas.height}\n`
    + `game, bot and list of rectangles: middle ${at(times.game, 0.5)} ms, 95% under ${at(times.game, 0.95)} ms\n`
    + `painting in software: middle ${at(times.paint, 0.5)} ms, 95% under ${at(times.paint, 0.95)} ms`;
}, points));
console.log(`share of a core ${share()}`);
await browser.close();
server.close();
