// Lets the page's bot play whole runs with every upgrade and compares the scores with the training's. Not part of test.sh:
// each takes minutes. Build first. Usage: node web/test/whole-runs.mjs [seed ...]

import assert from 'node:assert/strict';
import { json, wholeRun } from './node-game.mjs';

// The training's scores (rl/results/runs/final-round6+rhythm.csv there).
const SCORES = { 1022: 805807, 1050: 869765, 1052: 873525, 1092: 991560 };
const { stat } = json('best-run.json');

const seeds = process.argv.slice(2);
for (const seed of seeds.length ? seeds : Object.keys(SCORES)) {
  assert.ok(SCORES[seed], `no score of the training for seed ${seed}`);
  const from = performance.now();
  const score = await wholeRun({ seed: Number(seed), stat });
  const same = score === SCORES[seed];
  console.log(`seed ${seed}: ${score}, in training ${SCORES[seed]}: ${same ? 'the same' : 'DIFFERENT'} (${Math.round((performance.now() - from) / 1000)} s)`);
  if (!same) process.exitCode = 1;
}
