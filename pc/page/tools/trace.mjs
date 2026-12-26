// Writes a recording as a trace for ../../test/original.sh: the seed, then "keys hash" for every frame.   node tools/trace.mjs best-run.json trace.txt

import { readFileSync, writeFileSync } from 'node:fs';
import { hash, nodeGame, PAGE } from '../test/node-game.mjs';

const { RecordedKeys } = await import(`file://${PAGE}js/run.js`);
const { game } = await nodeGame();
const { seed, frames, keys } = JSON.parse(readFileSync(process.argv[2], 'utf8'));
game.start(seed, 0);
const lines = [seed, `0 ${hash(game)}`];
const pressed = new RecordedKeys(keys);
for (let i = 0; i < frames; i++) {
  const held = pressed.next();
  game.frame(held, false);
  lines.push(`${held} ${hash(game)}`);
}
writeFileSync(process.argv[3], `${lines.join('\n')}\n`);
