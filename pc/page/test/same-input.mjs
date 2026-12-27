// Compares the page's game file in Node with what bot/pcrl/Choices.java wrote: every choice, and every bit of the network's input at each tenth one.
//   node test/same-input.mjs choices.txt seed [whole]
// With `whole` the run is played on to the death after the last choice (the choices are those of a whole Java run), and score and frames must be equal.

import { readFileSync } from 'node:fs';
import { playInNode } from './same.mjs';

const [file, seed] = [process.argv[2], Number(process.argv[3])];
const lines = readFileSync(file, 'utf8').trimEnd().split('\n');
const [, score, frames] = lines.pop().split(' ').map(Number);
let n = 0;
let hashes = 0;
const toTheEnd = process.argv[4] === 'whole';
const run = await playInNode(seed, (direction, hash) => {
  if (toTheEnd && n >= lines.length) throw new Error(`Seed ${seed}: choice ${n} here, but Java made only ${lines.length}`);
  const here = hash === null ? `${direction}` : `${direction} ${hash}`;
  if (lines[n] !== here) throw new Error(`Seed ${seed}, choice ${n}: ${lines[n]} in Java, ${here} here`);
  if (hash !== null) hashes++;
  return ++n < lines.length || toTheEnd;
});
// Without `whole` the run stops at the last choice, which Java flew on to its end.
const whole = run.score === score && run.frames === frames;
if (toTheEnd && !whole) throw new Error(`${score} points in ${frames} frames in Java, ${run.score} in ${run.frames} here`);
console.log(`Seed ${seed}: ${n} choices and ${hashes} inputs the same as in Java${whole ? `, ${score} points in ${frames} frames` : ''}`);
