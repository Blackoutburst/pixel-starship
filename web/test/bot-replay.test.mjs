// The whole recording that the page shows, 4 hours and 35 minutes of play, to its last frame.

import assert from 'node:assert/strict';
import { test } from 'node:test';
import { json, wholeRun } from './node-game.mjs';

test('the recorded best run ends with the score of the training', async () => {
  const recording = json('best-run.json');
  assert.equal(recording.score, 991560);
  assert.equal(await wholeRun(recording), 991560);
});
