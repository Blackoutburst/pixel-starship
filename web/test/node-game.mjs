// The bot page's own game and bot from web/target, played in Node without a browser and without drawing. For whole runs with
// every upgrade: those are nearly a million frames long.

import { readFileSync } from 'node:fs';
import { join } from 'node:path';
import { pathToFileURL } from 'node:url';
import { SITE } from './helper.mjs';

const BOT = join(SITE, 'bot');
const load = (name) => import(pathToFileURL(join(BOT, 'js', name)).href);
export const json = (name) => JSON.parse(readFileSync(join(BOT, name), 'utf8'));

let game;
const files = { config: '2 false', score: '0 0 0 0.0', stat: '', ship: '0 0 0 0' };

async function start() {
  const nothing = () => {};
  globalThis.window = globalThis;
  window.pixelStarshipPlatform = {
    run: (compiled) => { game = compiled; },
    exit: nothing,
    now: () => performance.now(),
    readFile: (name) => files[name] ?? null,
    writeFile: (name, content) => { files[name] = content; },
    picture: () => 1,
    clear: nothing,
    drawQuads: nothing,
    playTrack: nothing,
    pauseTrack: nothing,
    seekTrack: nothing,
  };
  const { main } = await load('game.js');
  main([]);
  game.start();
}

// Plays to the death and returns the score. With choices it plays a recording, otherwise the bot plays.
export async function wholeRun({ seed, stat, choices }) {
  if (!game) await start();
  files.stat = stat;
  const { BotKeys, RecordedKeys, Run } = await load('run.js');
  const { Policy } = await load('policy.js');
  const run = new Run(game, seed, choices ? (g) => new RecordedKeys(g, choices)
    : (g) => new BotKeys(g, new Policy(json('bot.json'))));
  while (!run.over) run.tick(false);
  return run.score;
}
