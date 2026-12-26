// Does the bot play in the page as it did in training, and does the recorded run come out right?

import assert from 'node:assert/strict';
import { after, before, test } from 'node:test';
import { covered, json, openBot, playUntil, RECORDING, runToTheEnd, state, text } from './bot.helper.mjs';
import { launch, serve } from './helper.mjs';

const UPGRADED = json('data/training-run-upgraded.json');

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

// The training wrote down every key its bot pressed in these runs. The bot in the page sees the page's own game.
for (const [name, training, frames] of [
  ['its whole best run without upgrades', RECORDING, 20570],
  ['the first 15000 frames of its best run with every upgrade', UPGRADED, 15000],
]) {
  test(`in the page the live bot presses the same keys as in training: ${name}`, async () => {
    const game = await openBot(browser, server);
    await game.page.evaluate(async ({ seed, stat }) => {
      // The page's own module: what the bot gives the game is written down here, frame by frame.
      const { BotKeys } = await import(new URL('js/run.js', location.href));
      const { read } = BotKeys.prototype;
      window.pressed = [];
      BotKeys.prototype.read = function () {
        const keys = read.call(this);
        window.pressed.push(keys.join());
        return keys;
      };
      window.pixelStarshipBot.begin({ seed, stat, skip: false });
    }, training);
    const end = await playUntil(game, ({ over, score }) => over || score > frames);
    const pressed = await game.page.evaluate(() => window.pressed);
    const expected = training.keys.flatMap(([right, down, slow, count]) => Array(count).fill(`${right},${down},${slow}`));
    assert.ok(pressed.length >= frames, `only ${pressed.length} frames`);
    for (let i = 0; i < frames; i++) assert.equal(pressed[i], expected[i], `frame ${i}`);
    assert.equal(end.over, Boolean(training.score));
    if (training.score) assert.equal(end.score, training.score);
    assert.deepEqual(game.errors, []);
    await game.close();
  });
}

test('the recorded best run ends with the score of the training, and can be watched again', async () => {
  const game = await openBot(browser, server);
  await game.page.locator('#recorded').click();
  assert.equal(await text(game, '#who'), 'A bot is playing, recorded');
  assert.match(await text(game, '#upgrades'), /No upgrades/);
  assert.match(await text(game, '#note'), /20,570 points in 5:42/);
  await runToTheEnd(game);
  assert.equal((await state(game)).score, RECORDING.score);
  assert.equal(RECORDING.score, 20570);
  assert.equal(await text(game, '#score'), '20,570');
  assert.equal(await text(game, '#cover-title'), 'Run over at 20,570');
  await game.page.locator('#cover-button').click();
  assert.equal(await covered(game), false);
  assert.ok((await state(game)).score < 100);
  await runToTheEnd(game); // also after other runs in the same page
  assert.equal((await state(game)).score, RECORDING.score);
  await game.close();
});
