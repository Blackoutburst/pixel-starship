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
