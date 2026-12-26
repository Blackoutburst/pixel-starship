// The bot's input and network, without a browser: the same numbers as in training?

import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import { test } from 'node:test';
import { Features } from '../src/main/webapp/bot/js/features.js';
import { Policy, worldOf } from '../src/main/webapp/bot/js/policy.js';

const read = (path) => readFileSync(new URL(path, import.meta.url), 'utf8');
const bot = () => JSON.parse(read('../src/main/webapp/bot/bot.json'));

// Screens from the training version's own runs, with the input, output and choice it calculated there: runs with and
// without upgrades, up to 490000 points. A new bot.json keeps the inputs, but needs new outputs here.
const LOOKS = read('data/training-looks.jsonl').trim().split('\n').map((line) => JSON.parse(line));

test('on the same screens the bot gets the same input and makes the same choice as in training, bit for bit', () => {
  const policy = new Policy(bot());
  const features = new Features();
  assert.equal(LOOKS.length, 50);
  LOOKS.forEach(({ screen, pending, input, output, direction }, i) => {
    assert.deepEqual([...features.read(worldOf(screen), pending)], input.map(Math.fround), `input of screen ${i}`);
    assert.equal(policy.choose(worldOf(screen), pending), direction, `choice on screen ${i}`);
    assert.deepEqual([...policy.output], output.map(Math.fround), `output on screen ${i}`);
  });
  assert.ok(new Set(LOOKS.map((look) => look.direction)).size >= 6, 'the screens ask for many different directions');
});

test('a bot.json that does not fit is refused with the reason', () => {
  const changed = (change) => {
    const file = bot();
    change(file);
    return () => new Policy(file);
  };
  assert.throws(() => new Policy(null), /does not fit this page: its format/);
  assert.throws(changed((file) => { file.format = 'pixelstarship-policy-2'; }), /its format is "pixelstarship-policy-2"/);
  assert.throws(changed((file) => { file.input = 130; }), /it wants 130 numbers as input, this page gives 176/);
  assert.throws(changed((file) => { file.layers[1].bias.pop(); }), /its layers have the wrong size/);
  assert.throws(changed((file) => { file.layers.pop(); }), /it chooses between 128 directions, not 9/);
  assert.throws(changed((file) => { delete file.examples; }), /no examples/);
  assert.throws(changed((file) => { file.examples[2].input[30] += 0.01; }), /trained with another version of the input \(example 3\)/);
  assert.throws(changed((file) => { file.layers[2].bias[8] += 100; }), /chooses differently here than in training/);
});
