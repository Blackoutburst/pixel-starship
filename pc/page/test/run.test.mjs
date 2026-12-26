// The live run and the recording give the same result at every speed as in Node, whose runs ../test.sh compares with the simulation.

import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import { after, before, test } from 'node:test';
import { launch, open, serve } from './helper.mjs';
import { nodeGame, PAGE } from './node-game.mjs';

const SEED = 6; // dies after about 4400 frames, beyond the giant ship's arrival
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
  for (let i = 0; i < 20000 && !window.pcStarshipBot.state().over; i++) {
    window.runFrames(1, 4);
    if (i % 20 === 0) await new Promise((done) => setTimeout(done));
  }
  const { frames, score, power, shield, over } = window.pcStarshipBot.state();
  return { frames, score, power, shield, over };
});

for (const speed of [1, 4, 16, 64]) {
  test(`live run at speed ${speed}: the same as in Node`, async () => {
    const { BotKeys, Run } = await import(`file://${PAGE}js/run.js`);
    const { game } = await nodeGame();
    const about = read('bot.json');
    const { default: create } = await import(`file://${PAGE}${about.module}`);
    const run = new Run(game, SEED, new BotKeys(game, { ...about, create, settings: null }));
    while (!run.over) run.tick(false);

    const page = await open(browser, server.url, { clockwork: true, viewport: { width: 320, height: 480 } });
    await page.locator(`[data-speed="${speed}"]`).click();
    await page.evaluate((seed) => window.pcStarshipBot.begin({ seed }), SEED);
    const { frames, score, power, shield } = run;
    assert.deepEqual(await toTheEnd(page), { frames, score, power, shield, over: true });
    assert.deepEqual(page.errors, []);
    await page.context().close();
  });
}

test('a bot in the rhythm of the trained one: asked in every frame, a new choice every 6 frames, which works 6 frames later', async () => {
  const { BotKeys, Run } = await import(`file://${PAGE}js/run.js`);
  const { game } = await nodeGame();
  const FRAMES = 6;
  const looks = [];
  const create = () => { // as in README.md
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
  assert.match(await page.locator('#cover-title').textContent(), /^Run over at [\d,]+$/);
  assert.deepEqual(page.errors, []);
  await page.context().close();
});
