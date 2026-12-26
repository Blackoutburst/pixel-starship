// Pictures of the page's game at chosen frames of a trace (tools/trace.mjs, pc.Trace), 1920x1080, without the footer.
//   node tools/shots.mjs trace.txt 100,200 /some/folder

import { readFileSync, writeFileSync } from 'node:fs';
import { launch, open, serve } from '../test/helper.mjs';

const [, , trace, list, folder] = process.argv;
const lines = readFileSync(trace, 'utf8').trim().split('\n');
const server = await serve();
const browser = await launch();
const page = await open(browser, server.url, { clockwork: true, paint: true, viewport: { width: 1920, height: 1400 } });
const shots = await page.evaluate(({ seed, keys, frames }) => {
  const { game, screen } = window.pcStarshipBot;
  const canvas = document.getElementById('screen');
  if (canvas.width !== 1920 || canvas.height !== 1080) throw new Error(`${canvas.width}x${canvas.height}`);
  game.start(seed, 0);
  const pictures = {};
  keys.forEach((held, i) => {
    const draw = frames.includes(i + 1);
    game.help(held);
    if (draw) screen.begin();
    game.frame(held & 127, draw);
    if (!draw) return;
    screen.redraw();
    pictures[i + 1] = [canvas.toDataURL(), screen.quads, `${game.hashHigh()} ${game.hashLow()}`];
  });
  return pictures;
}, { seed: Number(lines[0]), keys: lines.slice(2).map((line) => Number(line.split(' ')[0])), frames: list.split(',').map(Number) });
for (const [frame, [picture, quads, hash]] of Object.entries(shots)) {
  const [high, low] = hash.split(' ').map((half) => BigInt(Number(half) >>> 0));
  const same = ((high << 32n) | low).toString(16) === lines[Number(frame) + 1].split(' ')[1];
  writeFileSync(`${folder}/${frame}.png`, Buffer.from(picture.split(',')[1], 'base64'));
  console.log(`frame ${frame}: ${quads} rectangles, ${same ? 'same state as the trace' : 'ANOTHER STATE THAN THE TRACE'}`);
}
if (page.errors.length) console.error(page.errors);
await browser.close();
server.close();
