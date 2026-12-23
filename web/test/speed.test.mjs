// The speed of the game at different refresh rates.

import assert from 'node:assert/strict';
import { after, before, test } from 'node:test';
import { launch, open, serve, stat } from './helper.mjs';

// 600 pixels per second on a 1080 pixel high screen.
const SPEED = 600;
const FILES = { stat: stat({ shield: 10 }), config: '0 false' };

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

async function playing(options = {}) {
  const game = await open(browser, server.url, { files: FILES, ...options });
  await game.play();
  return game;
}

test('the game and the ship are as fast at every refresh rate', async () => {
  const results = [];
  const game = await playing();
  for (const hz of [30, 50, 60, 75, 120, 144, 240]) {
    await game.refreshRate(hz);
    const before = await game.state();
    await game.page.keyboard.down('KeyD');
    await game.run(1);
    await game.page.keyboard.up('KeyD');
    const right = (await game.state()).ship.x - before.ship.x;
    await game.run(1);
    const after = await game.state();
    await game.page.keyboard.down('KeyA');
    await game.run(1);
    await game.page.keyboard.up('KeyA');
    results.push({ hz, right, score: after.score - before.score, speed: (after.camera - before.camera) / before.speed });
  }
  await game.close();
  for (const { hz, right, score, speed } of results) {
    // At most two of 60 ticks per second away: where a frame falls between two ticks.
    assert.ok(Math.abs(right - SPEED) <= 20, `${hz} Hz: ${right} pixels in a second`);
    assert.ok(Math.abs(score - 120) <= 2, `${hz} Hz: score ${score} in 2 seconds`);
    assert.ok(Math.abs(speed - 121) <= 3, `${hz} Hz: flew ${speed} times the speed at the start`);
  }
});

test("with the browser's own clock the game runs at 60 ticks per second", async () => {
  const game = await open(browser, server.url, { files: FILES, hz: null, context: { viewport: { width: 320, height: 180 } } });
  await game.page.waitForTimeout(300);
  await game.click(960, 220);
  await game.page.waitForTimeout(500);
  const measure = () => game.page.evaluate(() => [performance.now(), window.pixelStarship.state().score]);
  const [startTime, startScore] = await measure();
  await game.page.waitForTimeout(3000);
  const [endTime, endScore] = await measure();
  const perSecond = (endScore - startScore) / (endTime - startTime) * 1000;
  assert.ok(perSecond > 55 && perSecond < 63, `${perSecond} ticks per second`);
  await game.close();
});
