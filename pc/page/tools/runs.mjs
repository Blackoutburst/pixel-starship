// Plays whole runs of the bot in bot.json and says how good it is. With a file name it writes the best run there, for the "Recorded best" button.
//   node tools/runs.mjs 1 40 [best-run.json]      seeds 1 to 40

import { readFileSync, writeFileSync } from 'node:fs';
import { PAGE, nodeGame } from '../test/node-game.mjs';

const { BotKeys, Run } = await import(`file://${PAGE}js/run.js`);
const [from, to, file] = [Number(process.argv[2]), Number(process.argv[3]), process.argv[4]];
const LONGEST = 60 * 60 * 60 * 3;
const { game } = await nodeGame();
const about = JSON.parse(readFileSync(`${PAGE}bot.json`, 'utf8'));
const { default: create } = await import(`file://${PAGE}${about.module}`);
const settings = about.settings && JSON.parse(readFileSync(`${PAGE}${about.settings}`, 'utf8'));

let best = null;
const all = [];
for (let seed = from; seed <= to; seed++) {
  const keys = new BotKeys(game, { create, settings, every: about.every, delay: about.delay });
  const run = new Run(game, seed, keys);
  const list = [];
  const begin = performance.now();
  while (!run.over && run.frames < LONGEST) {
    run.tick(false);
    const held = keys.held;
    if (list.at(-2) === held) list[list.length - 1]++;
    else list.push(held, 1);
  }
  all.push({ seed, score: run.score, frames: run.frames, x: Math.round(game.distance()), perSecond: Math.round(run.frames / (performance.now() - begin) * 1000) });
  if (!best || run.score > best.score) best = { seed, score: run.score, frames: run.frames, keys: list };
}
const mean = (what) => Math.round(all.reduce((sum, run) => sum + run[what], 0) / all.length);
const middle = (what) => all.map((run) => run[what]).sort((a, b) => a - b)[Math.floor(all.length / 2)];
if (!file) for (const run of all) console.log(JSON.stringify(run));
console.log(JSON.stringify({ runs: all.length, meanScore: mean('score'), middleScore: middle('score'), meanFrames: mean('frames'), middleFrames: middle('frames'), best: { ...best, keys: best.keys.length } }));
if (file) writeFileSync(file, `${JSON.stringify({ about: `${all.length} runs, seeds ${from} to ${to}`, runs: all.length, mean: mean('score'), meanFrames: mean('frames'), ...best })}\n`);
