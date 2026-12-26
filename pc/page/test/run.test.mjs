// The trained bot plays in the page as in Java, at every speed, and the recording gives its score.

import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import { after, before, test } from 'node:test';
import { launch, open, serve } from './helper.mjs';
import { nodeGame, PAGE } from './node-game.mjs';
import { difference, JAVA_RUNS, playInPage, theBot } from './same.mjs';

const SEED = 1003;
const read = (name) => JSON.parse(readFileSync(`${PAGE}${name}`, 'utf8'));
let server;
let browser;
before(async () => {
  server = await serve();
  browser = await launch();
});
after(async () => {
  await browser?.close();
  server?.close();
});

const toTheEnd = (page) => page.evaluate(async () => {
  for (let i = 0; i < 60000 && !window.pcStarshipBot.state().over; i++) {
    window.runFrames(1, 4);
    if (i % 20 === 0) await new Promise((done) => setTimeout(done));
  }
  const { frames, score, power, shield, over } = window.pcStarshipBot.state();
  return { frames, score, power, shield, over };
});

// To frame 9000, far behind the giant ship's arrival. Whole runs take minutes: whole-runs.mjs.
for (const speed of [1, 4, 16, 64]) {
  test(`live at speed ${speed}: the trained bot makes the same choices as in Java`, async () => {
    const run = await playInPage(browser, server.url, SEED, speed, 1500);
    assert.deepEqual(run.errors, []);
    assert.ok(run.directions.length >= 1500);
    assert.equal(difference(JAVA_RUNS[SEED], run, false), null);
  });
}

test('the trained bot stays and fires for 6 frames, then holds each choice for 6', async () => {
  const { BotKeys, Run } = await import(`file://${PAGE}js/run.js`);
  const { game } = await nodeGame();
  const run = new Run(game, SEED, new BotKeys(game, await theBot()));
  const keys = [...JAVA_RUNS[SEED].flown].map((d) => 32 | [4, 0, 8][Math.floor(d / 3)] | [1, 0, 2][d % 3]);
  for (let frame = 0; frame < 600; frame++) {
    run.tick(false);
    assert.equal(run.held, keys[Math.floor(frame / 6)], `frame ${frame}`);
  }
});

test('weights that do not fit are refused', async () => {
  const { game } = await nodeGame();
  const { create, settings } = await theBot();
  for (const wrong of [{ input: 2 }, { frames: 5 }, { sizes: [195, 96, 96, 9] }, { sizes: [196, 64, 64, 9] }]) {
    assert.throws(() => create({ ...settings, ...wrong }, game), /do not fit/);
  }
});

test('another bot can be asked in every frame, with keys that work 6 frames later', async () => {
  const { BotKeys, Run } = await import(`file://${PAGE}js/run.js`);
  const { game } = await nodeGame();
  const FRAMES = 6;
  const looks = [];
  const create = () => {
    let frame = 0;
    let keys;
    return {
      choose(view) {
        if (frame++ % FRAMES === 0) {
          looks.push([...view.things.slice(0, view.count * 8)]);
          keys = looks.length % 2 ? 33 : 34;
        }
        return keys;
      },
    };
  };
  const run = new Run(game, SEED, new BotKeys(game, { create, settings: null, every: 1, delay: 6 }));
  const held = [];
  for (let i = 0; i < 30; i++) {
    run.tick(false);
    held.push(run.held);
  }
  assert.deepEqual(held, [0, 33, 34, 33, 34].flatMap((keys) => Array(6).fill(keys)));
  const ship = looks[0].findIndex((kind, at) => at % 8 === 0 && kind === 13);
  assert.deepEqual(looks[0].slice(ship, ship + 3), [13, 915, 495]); // also before the first frame
});

test('a bot sees the giant ship\'s beams from the frame they are fired in, where they then fly', async () => {
  const { View } = await import(`file://${PAGE}js/run.js`);
  const { game } = await nodeGame();
  const { seed, keys } = read('best-run.json');
  const { RecordedKeys } = await import(`file://${PAGE}js/run.js`);
  const pressed = new RecordedKeys(keys);
  game.start(seed, 0);
  const view = new View();
  const beams = () => {
    const { things, count } = view.read(game);
    return Array.from({ length: count }, (_, i) => [...things.slice(i * 8, i * 8 + 8)]).filter(([kind]) => kind === 17);
  };
  let first = [];
  for (let i = 0; i < 6000 && !first.length; i++) {
    game.frame(pressed.next(), false);
    first = beams();
  }
  assert.deepEqual(first.map(([, x, y]) => [x, y]), [[0, 135], [0, 400], [0, 680], [0, 940]]);
  game.frame(pressed.next(), false);
  const next = beams();
  assert.equal(next.length, 8);
  first.forEach(([, x, y, , , , dx, dy], i) => {
    assert.ok(Math.abs(next[i][1] - x - dx) < 1.01 && Math.abs(next[i][2] - y - dy) < 0.01, `${next[i]} after ${first[i]}`);
  });
});

test('the recorded best plays to its end and says so', async () => {
  const recording = read('best-run.json');
  const page = await open(browser, server.url, { clockwork: true, viewport: { width: 320, height: 480 } });
  await page.locator('#recorded').click();
  await page.waitForFunction(() => window.pcStarshipBot.state().frames !== undefined && !window.pcStarshipBot.state().live, null, { polling: 50 });
  await page.locator('[data-speed="64"]').click();
  const end = await toTheEnd(page);
  assert.deepEqual([end.frames, end.score], [recording.frames, recording.score]);
  // The score at the death is first; the game's own follows it while the last shots land (see page.test.mjs).
  assert.match(await page.locator('#cover-title').textContent(), new RegExp(`^Run over at ${recording.score.toLocaleString('en-US')}( \\([\\d,]+ with the last shots\\))?$`));
  assert.deepEqual(page.errors, []);
  await page.context().close();
});
