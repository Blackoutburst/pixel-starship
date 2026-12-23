// Menu, run, pause, death, restart, options, credits, exit and the Halloween theme.

import assert from 'node:assert/strict';
import { after, before, test } from 'node:test';
import { BUTTONS, launch, open, serve, stat } from './helper.mjs';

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

async function untilDead(game) {
  for (let i = 0; i < 120; i++) {
    await game.run(1);
    if ((await game.state()).dead) return;
  }
  assert.fail('The ship survived two minutes without moving');
}

test('a run: play, pause, continue, die, restart, back to the menu', async () => {
  const game = await open(browser, server.url, { files: { score: '3 100 7 0.0', config: '0 false' } });
  assert.equal((await game.state()).inMenu, true);
  await game.play();
  let state = await game.state();
  assert.equal(state.inMenu, false);
  assert.ok(state.score > 0);

  await game.click(...BUTTONS.pause);
  const paused = await game.state();
  assert.equal(paused.pause, true);
  await game.run(1);
  assert.deepEqual(await game.state(), paused, 'nothing moves while paused');
  await game.click(...BUTTONS.continue);
  assert.equal((await game.state()).pause, false);

  await untilDead(game);
  state = await game.state();
  assert.ok(state.highscore >= state.score && state.score > 100);
  assert.equal(state.coins, 100 + state.runCoins, 'the coins of the run are added once');
  const line = (await game.saved('score')).split(' ');
  assert.deepEqual(line.slice(0, 3).map(Number), [state.highscore, state.coins, 7]);

  // Where the ad button was: nothing to click, nothing doubled.
  await game.click(500, 480);
  assert.deepEqual(await game.state(), state);

  await game.click(...BUTTONS.restart);
  state = await game.state();
  assert.equal(state.dead, false);
  assert.ok(state.score < 20);
  assert.equal(state.runCoins, 0);

  await untilDead(game);
  await game.click(...BUTTONS.deadExit);
  assert.equal((await game.state()).inMenu, true);
  assert.deepEqual(game.errors, []);
  await game.close();
});

test('leaving a paused run', async () => {
  const game = await open(browser, server.url);
  await game.play();
  await game.click(...BUTTONS.pause);
  await game.click(...BUTTONS.pauseExit);
  const state = await game.state();
  assert.equal(state.inMenu, true);
  assert.equal(state.ship, null);
  await game.close();
});

test('options and credits', async () => {
  const game = await open(browser, server.url);
  await game.frames(10);
  await game.click(...BUTTONS.option);
  assert.equal((await game.state()).option, true);
  const seen = [];
  for (let i = 0; i < 3; i++) {
    await game.click(...BUTTONS.quality);
    seen.push((await game.state()).quality);
  }
  assert.deepEqual(seen, [0, 1, 2], 'high, then low, medium and high again');
  await game.click(...BUTTONS.sound);
  assert.equal((await game.state()).muted, true);
  assert.equal(await game.saved('config'), '2 true');
  await game.click(...BUTTONS.optionsBack);
  assert.equal((await game.state()).option, false);
  await game.click(...BUTTONS.credit);
  assert.equal((await game.state()).credit, true);
  await game.click(...BUTTONS.creditsBack);
  assert.equal((await game.state()).credit, false);
  await game.close();
});

test('exit ends the game and offers to start again', async () => {
  const game = await open(browser, server.url);
  await game.page.evaluate(() => { window.close = () => {}; });
  await game.frames(10);
  await game.click(...BUTTONS.exit);
  assert.equal(await game.page.locator('#again').isVisible(), true);
  await game.page.locator('#again').click();
  await game.page.waitForFunction(() => window.pixelStarship, null, { polling: 50 });
  assert.equal((await game.state()).inMenu, true);
  await game.close();
});

test('dragging with a finger moves the ship by as much as the finger', async () => {
  const game = await open(browser, server.url, {
    files: { stat: stat({ shield: 10 }), config: '0 false' },
    context: { viewport: { width: 844, height: 390 }, hasTouch: true, isMobile: true },
  });
  const cdp = await game.context.newCDPSession(game.page);
  const touch = async (type, ...points) => cdp.send('Input.dispatchTouchEvent', {
    type,
    touchPoints: await Promise.all(points.map(async ([x, y], id) => {
      const [left, top] = await game.at(x, y);
      return { x: left, y: top, id };
    })),
  });
  await game.frames(10);
  await touch('touchStart', BUTTONS.play);
  await touch('touchEnd');
  await game.frames(10);
  const { ship } = await game.state();
  // Start and move arrive between the same two frames, far away from the ship.
  await touch('touchStart', [300, 900]);
  await touch('touchMove', [500, 700]);
  await game.frames(3);
  let now = (await game.state()).ship;
  assert.ok(Math.abs(now.x - ship.x - 200) < 3 && Math.abs(now.y - ship.y + 200) < 3, JSON.stringify(now));
  // A second finger changes nothing.
  await touch('touchMove', [500, 700], [1500, 200]);
  await game.frames(3);
  now = (await game.state()).ship;
  assert.ok(Math.abs(now.x - ship.x - 200) < 3, JSON.stringify(now));
  await touch('touchEnd');
  await game.close();
});

test('the Halloween theme shows on 30 and 31 October and 1 November only', async () => {
  const pictures = async (date) => {
    const game = await open(browser, server.url, { date });
    const names = game.requests.map((url) => url.split('/').at(-1));
    assert.deepEqual(game.errors, []);
    await game.close();
    return names;
  };
  const days = {
    '2026-10-29T23:00:00': false, '2026-10-30T01:00:00': true, '2026-10-31T12:00:00': true,
    '2026-11-01T23:00:00': true, '2026-11-02T01:00:00': false,
  };
  for (const [date, halloween] of Object.entries(days)) {
    const names = await pictures(date);
    assert.equal(names.includes('hbackground.png'), halloween, date);
    assert.equal(names.includes('background.png'), !halloween, date);
  }
});
