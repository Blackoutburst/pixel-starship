// Does the bot play in the page as it did in training, and does the recorded run come out right?

import assert from 'node:assert/strict';
import { after, before, test } from 'node:test';
import { covered, FRESH, openBot, playUntil, RECORDING, runToTheEnd, shortRecording, showRecording, state, text } from './bot.helper.mjs';
import { launch, serve } from './helper.mjs';

// Direction by direction, as the bot chose them; see RecordedKeys in run.js.
const choicesOf = ({ choices }) => [...choices.matchAll(/(\d)([a-j]*)/g)].flatMap(([, direction, times]) => (
  Array(Number([...times].map((letter) => letter.charCodeAt(0) - 97).join('')) || 1).fill(Number(direction))));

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
  ...FRESH.map((run) => [`a whole run without upgrades, seed ${run.seed}`, run, run.score]),
  ['the first 15000 frames of its best run with every upgrade', RECORDING, 15000],
]) {
  test(`in the page the live bot presses the same keys as in training: ${name}`, async () => {
    const game = await openBot(browser, server);
    await game.page.evaluate(async ({ seed, stat }) => {
      // The page's own module: what the bot gives the game is written down here, choice by choice.
      const { BotKeys } = await import(new URL('js/run.js', location.href));
      const { read } = BotKeys.prototype;
      window.pressed = [];
      let frame = 0;
      BotKeys.prototype.read = function () {
        const keys = read.call(this);
        if (frame++ % 6 === 0) window.pressed.push(this.held);
        return keys;
      };
      window.pixelStarshipBot.begin({ seed, stat, skip: false });
    }, training);
    const end = await playUntil(game, ({ over, score }) => over || score > frames);
    const pressed = await game.page.evaluate(() => window.pressed);
    const expected = choicesOf(training);
    const count = Math.floor(frames / 6);
    assert.ok(pressed.length >= count, `only ${pressed.length} choices`);
    for (let i = 0; i < count; i++) assert.equal(pressed[i], expected[i], `choice ${i}`);
    assert.equal(end.over, frames === training.score);
    if (end.over) assert.equal(end.score, training.score);
    assert.deepEqual(game.errors, []);
    await game.close();
  });
}

// Its end is in bot-replay.test.mjs.
test('the recording is the best run, with every upgrade, and starts with the quiet part at high speed', async () => {
  const game = await openBot(browser, server);
  assert.ok(!game.requests.some((url) => url.endsWith('best-run.json')), 'a visit loads the recording before it is asked for');
  await showRecording(game);
  assert.equal(await text(game, '#who'), 'A bot is playing, recorded');
  assert.match(await text(game, '#upgrades'), /Laser power 10\/10/);
  assert.match(await text(game, '#note'), /^Its best of 100 runs: 991,560 points in 4:35:26\./);
  const first = await playUntil(game, ({ skipping }) => !skipping);
  assert.ok(first.score <= 7200 && (first.score >= 4900 || first.skippingFor >= 10000), `stopped skipping at ${first.score}`);
  assert.match(await text(game, '#note'), /in 4:35:26\. The first \d:\d\d went by at high speed\.$/);
  await game.close();
});

test('a recording ends with its score, and can be watched again', async () => {
  const game = await openBot(browser, server);
  await shortRecording(game);
  await showRecording(game);
  await runToTheEnd(game);
  assert.equal((await state(game)).score, 19570);
  assert.equal(await text(game, '#score'), '19,570');
  assert.equal(await text(game, '#cover-title'), 'Run over at 19,570');
  await game.page.locator('#cover-button').click();
  assert.equal(await covered(game), false);
  assert.ok((await state(game)).score < 100);
  await runToTheEnd(game); // also after other runs in the same page
  assert.equal((await state(game)).score, 19570);
  await game.close();
});

test('a recording that cannot be loaded says so, and can be tried again', async () => {
  const game = await openBot(browser, server);
  await game.page.route('**/bot/best-run.json', (route) => route.fulfill({ status: 503 }));
  await game.page.locator('#recorded').click();
  await game.page.waitForFunction(() => document.getElementById('cover-title').textContent === 'The recording cannot be played.', null, { polling: 20 });
  await game.page.unroute('**/bot/best-run.json');
  await showRecording(game);
  assert.equal(await covered(game), false);
  await game.close();
});
