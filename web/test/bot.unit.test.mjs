// The bot's input, hit count, memory, network and rule, without a browser: the same numbers as in training?

import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import { test } from 'node:test';
import { gunzipSync } from 'node:zlib';
import { Features } from '../src/main/webapp/bot/js/features.js';
import { Policy, worldOf } from '../src/main/webapp/bot/js/policy.js';
import { Rhythm } from '../src/main/webapp/bot/js/rhythm.js';
import { RecordedKeys } from '../src/main/webapp/bot/js/run.js';

const file = (path) => readFileSync(new URL(path, import.meta.url));
const bot = () => JSON.parse(file('../src/main/webapp/bot/bot.json'));

// Screens from the training version's own best run with every upgrade, with everything it worked out there: 90 looks in a
// row at about 2000, 300000, 700000 and 950000 points, and the last 90 before its death at 991560. See "A better bot" in
// ../README.md.
const LOOKS = gunzipSync(file('data/training-looks.jsonl.gz')).toString().trim().split('\n').map((line) => JSON.parse(line));
const IN_A_ROW = 90;
// The memory starts empty in the middle of a run here. A pink ship fires only every 301 frames, 50 looks; after this many
// looks it knows every enemy that the training knew.
const REMEMBERS = 60;

test('the recorded screens are late and crowded ones too', () => {
  assert.equal(LOOKS.length, 5 * IN_A_ROW);
  LOOKS.forEach(({ begins }, i) => assert.equal(begins, i % IN_A_ROW === 0));
  assert.ok(LOOKS.filter(({ screen }) => screen.score > 900000).length >= 2 * IN_A_ROW);
  assert.ok(LOOKS.some(({ screen }) => screen.hazards.length > 100));
  assert.ok(LOOKS.some(({ screen }) => screen.enemies.length > 10));
  assert.ok(LOOKS.some(({ least }) => Math.min(...least) >= 1), 'no screen where every way costs shields');
  const overruled = LOOKS.filter(({ output, direction }) => output.indexOf(Math.max(...output)) !== direction);
  assert.ok(overruled.length >= 10, `the rule changes only ${overruled.length} choices`);
});

test('on the same screens the bot counts the same hits, gets the same input and makes the same choice as in training, bit for bit', () => {
  const policy = new Policy(bot());
  const features = new Features();
  LOOKS.forEach(({ screen, pending, soon, least, kept, input, output, direction }, i) => {
    assert.deepEqual([...features.read(worldOf(screen), pending)], input.map(Math.fround), `input of screen ${i}`);
    assert.deepEqual([...features.counts.soon], soon, `hits soon on screen ${i}`);
    assert.deepEqual([...features.counts.least], least, `fewest hits on screen ${i}`);
    assert.deepEqual([...features.counts.kept], kept, `hits when kept on screen ${i}`);
    assert.equal(policy.choose(worldOf(screen), pending), direction, `choice on screen ${i}`);
    assert.deepEqual([...policy.output], output.map(Math.fround), `output on screen ${i}`);
  });
});

test('the memory of when the enemies fire says the same as in training', () => {
  let rhythm;
  let compared = 0;
  LOOKS.forEach(({ begins, screen }, i) => {
    if (begins) rhythm = new Rhythm();
    const world = worldOf({ ...screen, enemies: screen.enemies.map(([x, y, type]) => [x, y, type, 0, 0, 0]) });
    rhythm.see(world);
    if (i % IN_A_ROW < REMEMBERS) return;
    screen.enemies.forEach(([, , , ...expected], n) => {
      assert.deepEqual([world.enemyNext[n], world.enemyBeam[n], world.enemyTurn[n]], expected, `enemy ${n} on screen ${i}`);
      compared++;
    });
  });
  assert.ok(compared > 500, `only ${compared} enemies`);
});

test('a recording is read as it was written', () => {
  const keys = new RecordedKeys({ look() {} }, '4bc18c0');
  const read = Array.from({ length: 6 * 18 }, () => keys.read().join());
  const expected = [...Array(12).fill('0,0,0'), '-1,0,0', '1,1,0', '1,1,0', '-1,-1,0', '0,0,0', '0,0,0'];
  assert.deepEqual(read, expected.flatMap((key) => Array(6).fill(key)));
});

test('a bot.json that does not fit is refused with the reason', () => {
  const changed = (change) => {
    const content = bot();
    change(content);
    return () => new Policy(content);
  };
  assert.throws(() => new Policy(null), /does not fit this page: its format/);
  assert.throws(changed((content) => { content.format = 'pixelstarship-policy-1'; }), /its format is "pixelstarship-policy-1"/);
  assert.throws(changed((content) => { content.input = 176; }), /it wants 176 numbers as input, this page gives 233/);
  assert.throws(changed((content) => { content.count = 3; }), /another count of the hits \(3, not 4\)/);
  assert.throws(changed((content) => { delete content.rule; }), /its rule is not "strict"/);
  assert.throws(changed((content) => { content.layers[1].bias.pop(); }), /its layers have the wrong size/);
  assert.throws(changed((content) => { content.layers.pop(); }), /it chooses between 128 directions, not 9/);
  assert.throws(changed((content) => { delete content.examples; }), /no examples/);
  assert.throws(changed((content) => { content.examples[2].input[30] += 0.01; }), /trained with another version of the input \(example 3\)/);
  assert.throws(changed((content) => { content.layers[2].bias[8] += 100; }), /chooses differently here than in training/);
});
