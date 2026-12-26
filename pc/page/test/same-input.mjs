// Compares the page's game file in Node with what bot/pcrl/Choices.java wrote: every choice, and every bit of the network's input at each tenth one.
//   node test/same-input.mjs choices.txt seed

import { readFileSync } from 'node:fs';
import { playInNode } from './same.mjs';

const [file, seed] = [process.argv[2], Number(process.argv[3])];
const lines = readFileSync(file, 'utf8').trimEnd().split('\n');
const [, score, frames] = lines.pop().split(' ').map(Number);
let n = 0;
let hashes = 0;
const run = await playInNode(seed, (direction, hash) => {
  const here = hash === null ? `${direction}` : `${direction} ${hash}`;
  if (lines[n] !== here) throw new Error(`Seed ${seed}, choice ${n}: ${lines[n]} in Java, ${here} here`);
  if (hash !== null) hashes++;
  return ++n < lines.length;
});
// When Java stopped early, it flew the choice before the last to its end and this run did not.
const whole = run.score === score && run.frames === frames;
if (process.argv[4] === 'whole' && !whole) throw new Error(`${score} points in ${frames} frames in Java, ${run.score} in ${run.frames} here`);
console.log(`Seed ${seed}: ${n} choices and ${hashes} inputs the same as in Java${whole ? `, ${score} points in ${frames} frames` : ''}`);
