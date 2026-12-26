// The page where the bot plays: its buttons, the player's saved data, sound, phones.

import assert from 'node:assert/strict';
import { readdirSync, readFileSync } from 'node:fs';
import { join } from 'node:path';
import { after, before, test } from 'node:test';
import { covered, FRESH, openBot, playUntil, runToTheEnd, state, text } from './bot.helper.mjs';
import { launch, serve, SITE, stat } from './helper.mjs';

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

test('the page never touches the saved coins, upgrades, looks and high score', async () => {
  const files = { config: '1 false', score: '4321 98765 43 1234.5', stat: `3 2 1 0 0 1${' true'.repeat(23)}`, ship: '1 4 2 5' };
  const game = await openBot(browser, server, { files });
  const before = await game.page.evaluate(() => JSON.stringify(Object.entries(localStorage).sort()));
  for (const [name, content] of Object.entries(files)) assert.equal(await game.saved(name), content);
  // From here on any use of the browser's storage is written down. The page starts anew with it.
  await game.page.addInitScript(() => {
    window.used = [];
    for (const name of ['localStorage', 'sessionStorage', 'indexedDB', 'caches']) {
      const real = window[name];
      Object.defineProperty(window, name, { get: () => {
        if (!window.checking) window.used.push(name);
        return real;
      } });
    }
    for (const name of ['getItem', 'setItem', 'removeItem', 'clear', 'key']) {
      const real = Storage.prototype[name];
      Storage.prototype[name] = function (...args) {
        if (!window.checking) window.used.push(name);
        return real.apply(this, args);
      };
    }
  });
  await game.page.reload();
  await game.page.waitForFunction(() => window.pixelStarshipBot, null, { polling: 50 });
  await game.page.evaluate(() => { window.used.length = 0; }); // the test's own script fills the storage

  // A whole live run to its end and into the next, the recording, and every button.
  await game.page.evaluate((save) => window.pixelStarshipBot.begin({ seed: 17, stat: save, skip: false }), stat());
  assert.equal((await state(game)).files.score, '0 0 0 0.0', 'the high score of the player is not read');
  await runToTheEnd(game);
  await game.run(12);
  for (const id of ['#recorded', '#sound', '#pause', '#pause', '#restart', '#live', '#sound']) {
    await game.page.locator(id).click();
    await game.frames(30);
  }
  const { used, after: now } = await game.page.evaluate(() => {
    window.checking = true;
    return { used: window.used, after: JSON.stringify(Object.entries(localStorage).sort()) };
  });
  assert.deepEqual(used, []);
  assert.equal(now, before);

  // And the normal game finds everything as it was.
  await game.page.goto(server.url);
  await game.page.waitForFunction(() => window.pixelStarship, null, { polling: 50 });
  await game.frames(10);
  const normal = await game.state();
  assert.deepEqual([normal.highscore, normal.coins, normal.crystals, normal.quality], [4321, 98765, 43, 1]);
  await game.close();
});

test('no file of the bot page knows the storage of the browser', () => {
  const folder = join(SITE, 'bot');
  const names = readdirSync(folder, { recursive: true }).filter((name) => /\.(js|html)$/.test(name));
  assert.ok(names.length >= 7);
  for (const name of names) {
    assert.doesNotMatch(readFileSync(join(folder, name), 'utf8'), /localStorage|sessionStorage|indexedDB|cookie|files\.js/, name);
  }
});

test('a visit starts with the bot already fighting, with every upgrade, and each run is another one', async () => {
  const game = await openBot(browser, server);
  await game.frames(1);
  assert.ok((await state(game)).skipping);
  assert.ok(await game.page.locator('#skipping').isVisible());
  const first = await playUntil(game, ({ skipping }) => !skipping);
  // To the first enemy at full speed, or for 10 seconds when the computer running the test is too busy to get there.
  assert.ok(first.score <= 7200 && (first.score >= 4900 || first.skippingFor >= 10000), `stopped skipping at ${first.score}`);
  assert.equal(first.dying, false);
  await game.frames(1);
  assert.equal(await game.page.locator('#skipping').isVisible(), false);
  assert.equal(await text(game, '#who'), 'A bot is playing, live');
  assert.match(await text(game, '#note'), /^Every run is new\. Usually it gets about 930,000 points, in 4:18:20\. The first \d:\d\d went by at high speed\.$/);
  for (const upgrade of ['Laser power 10/10', 'Shield 10/10', 'Shield pickups', 'Bouncing laser 2/2', 'Piercing laser', 'Coin magnet']) {
    assert.ok((await text(game, '#upgrades')).includes(upgrade), upgrade);
  }
  const play = () => game.page.evaluate(() => {
    window.pixelStarshipBot.begin({ skip: false });
    const held = [];
    for (let i = 0; i < 1200; i++) {
      window.runFrames(1);
      held.push(window.pixelStarshipBot.state().held);
    }
    return held.join('');
  });
  assert.notEqual(await play(), await play());
  await game.close();
});

test('speed, pause and restart', async () => {
  const game = await openBot(browser, server);
  await game.page.evaluate(() => window.pixelStarshipBot.begin({ seed: 3, skip: false }));
  const played = async (frames) => {
    const { score } = await state(game);
    await game.frames(frames);
    return (await state(game)).score - score;
  };
  assert.equal(await played(60), 60);
  assert.equal(await text(game, '#score'), String((await state(game)).score));
  await game.page.locator('[data-speed="4"]').click();
  // A little less when the computer running the test is too busy for 4 times.
  const between = (value, low, high) => assert.ok(value >= low && value <= high, `${value} is not ${low} to ${high}`);
  between(await played(30), 80, 120);
  assert.equal(await game.page.locator('[data-speed="4"]').getAttribute('aria-pressed'), 'true');
  assert.equal(await game.page.locator('[data-speed="1"]').getAttribute('aria-pressed'), 'false');

  await game.page.locator('#pause').click();
  assert.equal(await played(60), 0);
  assert.equal(await text(game, '#cover-title'), 'Paused');
  assert.equal(await text(game, '#pause'), 'Continue');
  await game.page.locator('#cover-button').click();
  await game.frames(1);
  assert.equal(await covered(game), false);
  between(await played(10), 20, 40);
  await game.page.locator('#screen').click(); // on the picture, as on a video
  assert.equal(await played(10), 0);
  await game.page.mouse.click(5, 60); // beside the button: also on the picture
  await game.frames(1);
  between(await played(10), 20, 40);
  await game.page.keyboard.press('Escape');
  assert.equal(await played(10), 0);
  await game.page.keyboard.press('Escape');
  await game.frames(1);
  between(await played(10), 20, 40);

  // The game's own buttons and keys are not the visitor's here.
  await game.page.keyboard.down('KeyD');
  await game.frames(5);
  await game.page.keyboard.up('KeyD');
  assert.equal((await state(game)).paused, false);

  await game.page.locator('#restart').click();
  assert.equal((await state(game)).score, 1);
  assert.equal((await state(game)).speed, 4);
  await game.close();
});

test('after a live run the next one starts by itself', async () => {
  const game = await openBot(browser, server);
  await game.page.evaluate(({ seed, stat: save }) => window.pixelStarshipBot.begin({ seed, stat: save, skip: false }), FRESH[1]);
  await runToTheEnd(game);
  await game.run(1);
  assert.equal(await text(game, '#cover-title'), 'Run over at 19,570');
  assert.match(await text(game, '#cover-text'), /^It played for 5:26\. Next run in \d+ s\.$/);
  await game.run(10);
  const next = await state(game);
  assert.equal(next.over, false);
  assert.ok(next.score < 19570);
  assert.match(await text(game, '#upgrades'), /Laser power 10\/10/);
  await game.close();
});

test('sound: the first click on the button turns it on, the next one off; pausing is silent', async () => {
  const game = await openBot(browser, server, { music: true });
  const hears = async (expected) => {
    for (let i = 0; i < 100; i++) {
      const { audible } = await state(game);
      await game.frames(1); // the button shows it from the next picture on
      if (audible.join() === expected) return;
      await game.page.waitForTimeout(50);
    }
    assert.fail(`playing [${(await state(game)).audible}] instead of [${expected}]`);
  };
  await hears('game'); // this browser allows sound at any time
  assert.equal(await text(game, '#sound'), 'Mute');
  await game.page.locator('#pause').click();
  await hears('');
  assert.equal(await text(game, '#sound'), 'Mute');
  await game.page.locator('#pause').click();
  await hears('game');
  await game.page.locator('#sound').click();
  await hears('');
  assert.equal(await text(game, '#sound'), 'Sound on');
  await game.page.locator('#restart').click();
  await hears('');
  await game.page.locator('#sound').click();
  await hears('game');
  await game.close();

  // As a normal browser does it: silent until a click is made, whatever the click is on.
  const page = await browser.newPage();
  await page.addInitScript(() => {
    window.AudioContext = class extends AudioContext {
      #allowed = false;
      constructor() {
        super();
        super.suspend();
        addEventListener('pointerdown', () => { this.#allowed = true; }, { capture: true });
      }
      resume() {
        return this.#allowed ? super.resume() : Promise.reject(new Error('blocked'));
      }
    };
  });
  await page.goto(`${server.url}bot/`);
  await page.waitForFunction(() => window.pixelStarshipBot && document.getElementById('sound').textContent === 'Sound on', null, { polling: 50 });
  await page.waitForTimeout(1000);
  assert.deepEqual(await page.evaluate(() => window.pixelStarshipBot.state().audible), []);
  await page.locator('#sound').click();
  await page.waitForFunction(() => window.pixelStarshipBot.state().audible.join() === 'game', null, { polling: 50 });
  await page.waitForTimeout(500);
  assert.equal(await page.locator('#sound').textContent(), 'Mute');
  await page.close();
});

test('a bot.json that does not fit gives a clear message, and the recording still plays', async () => {
  const context = await browser.newContext({ viewport: { width: 960, height: 640 } });
  const page = await context.newPage();
  await page.route('**/bot/bot.json', async (route) => {
    const file = await (await route.fetch()).json();
    await route.fulfill({ json: { ...file, input: 130 } });
  });
  await page.goto(`${server.url}bot/`);
  await page.waitForFunction(() => window.pixelStarshipBot, null, { polling: 50 });
  assert.equal(await page.locator('#cover-title').textContent(), 'The bot cannot play live.');
  assert.match(await page.locator('#cover-text').textContent(), /it wants 130 numbers as input, this page gives 233/);
  await page.locator('#recorded').click();
  await page.waitForFunction(() => window.pixelStarshipBot.state().score > 5, null, { polling: 50 });
  assert.equal(await page.locator('#cover').isVisible(), false);
  await context.close();
});

test('everything comes from the same site, and everything is there', async () => {
  const context = await browser.newContext();
  const page = await context.newPage();
  const requests = [];
  const failed = [];
  page.on('request', (request) => requests.push(request.url()));
  page.on('response', (response) => response.ok() || failed.push(response.url()));
  page.on('requestfailed', (request) => failed.push(request.url()));
  await page.goto(`${server.url}bot/`);
  await page.waitForFunction(() => window.pixelStarshipBot, null, { polling: 50 });
  await page.locator('#recorded').click();
  // The music comes last, once the game can be seen.
  for (let i = 0; i < 200 && !requests.some((url) => url.endsWith('/audio/game.mp3')); i++) await page.waitForTimeout(50);
  assert.ok(requests.some((url) => url.endsWith('/audio/game.mp3')), 'no music');
  await page.waitForLoadState('networkidle');
  assert.deepEqual(failed, []);
  assert.deepEqual(requests.filter((url) => !url.startsWith(server.url)), []);
  assert.ok(requests.length > 80, `only ${requests.length} requests`);
  assert.equal(await page.locator('header a').evaluate((link) => link.href), server.url);
  await context.close();
});

for (const [name, width, height] of [['upright', 390, 844], ['on its side', 844, 390], ['small and upright', 360, 640]]) {
  test(`a phone ${name}: everything fits and works with a finger`, async () => {
    const game = await openBot(browser, server, { context: { viewport: { width, height }, hasTouch: true, isMobile: true, deviceScaleFactor: 2 } });
    await game.frames(2);
    const boxes = await game.page.evaluate(() => [...document.querySelectorAll('#controls button, #screen, header a, #score')]
      .map((element) => ({ name: element.id || element.textContent, button: element.tagName === 'BUTTON', ...element.getBoundingClientRect().toJSON() })));
    for (const box of boxes) {
      assert.ok(box.left >= -0.5 && box.right <= width + 0.5, `${box.name} is wider than the screen`);
      assert.ok(box.top >= -0.5 && box.bottom <= height + 0.5, `${box.name} is below the edge`);
      if (box.button) assert.ok(box.height >= 40 && box.width >= 36, `${box.name} is too small for a finger`);
    }
    const picture = boxes.find((box) => box.name === 'screen');
    assert.ok(Math.abs(picture.width / picture.height - 16 / 9) < 0.02);
    assert.ok(picture.width >= Math.min(width - 2, 580), `the picture is only ${picture.width} wide`);

    await game.page.locator('[data-speed="16"]').tap();
    assert.equal((await state(game)).speed, 16);
    await game.page.locator('#pause').tap();
    assert.equal((await state(game)).paused, true);
    await game.page.locator('#cover-button').tap();
    assert.equal((await state(game)).paused, false);
    await game.page.locator('#recorded').tap();
    assert.equal((await state(game)).live, false);
    await game.close();
  });
}
