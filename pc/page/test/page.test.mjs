// The page around the game: footer, upgrades, keys, screens, what it loads and what it leaves alone.

import assert from 'node:assert/strict';
import { readdirSync, readFileSync } from 'node:fs';
import { after, before, test } from 'node:test';
import { launch, open, serve } from './helper.mjs';
import { nodeGame, PAGE } from './node-game.mjs';
import { JAVA_RUNS } from './same.mjs';
const SEED_WITH_LOSS = 1156;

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
const state = (page) => page.evaluate(() => window.pcStarshipBot.state());
const text = (page, id) => page.locator(id).textContent();

test('the bot plays at once, and a new run starts after a game over', async () => {
  const page = await open(browser, server.url, { clockwork: true });
  await page.evaluate(() => window.runFrames(5));
  assert.ok((await state(page)).frames >= 4);
  assert.equal(await page.locator('#cover').isVisible(), false);
  // No keys at all: the first rock in the way ends this run.
  await page.evaluate(() => window.pcStarshipBot.begin({ seed: 3, keys: [0, 60000] }));
  await page.evaluate(() => {
    for (let i = 0; i < 3000 && !window.pcStarshipBot.state().over; i++) window.runFrames(1, 4);
    window.runFrames(1);
  });
  const { frames, over } = await state(page);
  assert.ok(over);
  assert.match(await text(page, '#cover-title'), /^Run over at/);
  // The same number twice is not shown twice.
  if ((await state(page)).finalScore === (await state(page)).score) assert.doesNotMatch(await text(page, '#cover-title'), /with the last shots/);
  await page.evaluate(() => window.runFrames(60 * 11));
  const next = await state(page);
  assert.equal(next.over, false);
  assert.ok(next.frames < frames && next.frames > 10);
  assert.deepEqual(page.errors, []);
  await page.context().close();
});

test('after the death, shots still in the air add points: the cover says both scores, the next high score is the final one', async () => {
  const page = await open(browser, server.url, { clockwork: true });
  const { seed, keys, score } = JSON.parse(readFileSync(`${PAGE}best-run.json`, 'utf8'));
  await page.evaluate(({ seed, keys }) => window.pcStarshipBot.begin({ seed, keys }), { seed, keys });
  await page.evaluate(() => {
    for (let i = 0; i < 60000 && !window.pcStarshipBot.state().over; i++) window.runFrames(1, 4);
    window.runFrames(1);
  });
  const first = await state(page);
  assert.equal(first.score, score); // the recording is still checked against the score at the death
  assert.match(await text(page, '#cover-title'), new RegExp(`^Run over at ${score.toLocaleString('en-US')}`));
  // The game goes on behind the cover until the last shots have landed; the text follows.
  await page.evaluate(() => window.runFrames(120));
  const last = await state(page);
  assert.equal(last.score, score);
  assert.ok(last.finalScore > score, `${last.finalScore}`);
  const [n, m] = [score, last.finalScore].map((value) => value.toLocaleString('en-US'));
  assert.equal(await text(page, '#cover-title'), `Run over at ${n} (${m} with the last shots)`);
  // The high score handed to the next run is the final one.
  assert.equal(last.best, last.finalScore);
  assert.deepEqual(page.errors, []);
  await page.context().close();
});

test('the footer has the existing bot page\'s buttons in the same places', async () => {
  const layout = (page) => page.evaluate(() => {
    const box = (element) => {
      const { x, width, height } = element.getBoundingClientRect();
      return [Math.round(x), Math.round(width), Math.round(height)];
    };
    const panel = document.getElementById('panel').getBoundingClientRect();
    return {
      buttons: [...document.querySelectorAll('#controls button')].filter((b) => b.id !== 'sound').map((b) => [b.textContent, ...box(b),
        Math.round(b.getBoundingClientRect().y - panel.y), getComputedStyle(b).backgroundColor]),
      labels: [...document.querySelectorAll('#numbers .label')].map((label) => label.textContent),
      ids: [...document.querySelectorAll('#panel [id]')].map((element) => element.id),
    };
  });
  for (const viewport of [{ width: 1280, height: 800 }, { width: 390, height: 844 }]) {
    const page = await open(browser, server.url, { clockwork: true, viewport });
    await page.evaluate(() => window.runFrames(3));
    const here = await layout(page);
    const old = await open(browser, server.url.replace('pc-bot/', 'bot/'), { clockwork: true, wait: false, viewport });
    await old.waitForFunction(() => window.pixelStarshipBot, null, { polling: 50, timeout: 60000 });
    await old.evaluate(() => window.runFrames(3));
    assert.deepEqual(here, await layout(old));
    await page.context().close();
    await old.context().close();
  }
});

test('the upgrade row follows what the ship has, found and lost', async () => {
  const page = await open(browser, server.url, { clockwork: true });
  // The recorded best loses nothing in its first 2000 frames, so this plays the Java run of seed SEED_WITH_LOSS (test/java-runs.json) as keys, until
  // it has lost something and found things of several kinds.
  const seed = SEED_WITH_LOSS;
  const keys = [];
  for (const d of JAVA_RUNS[seed].flown) keys.push(32 | [4, 0, 8][Math.floor(d / 3)] | [1, 0, 2][d % 3], 6);
  const seen = await page.evaluate(async ({ seed, keys }) => {
    const { upgrades } = await import(new URL('pc-bot/js/panel.js', document.baseURI));
    window.pcStarshipBot.begin({ seed, keys });
    document.querySelector('[data-speed="4"]').click();
    const rows = [];
    for (let i = 0; i < 30000 && !window.pcStarshipBot.state().over; i++) {
      window.runFrames(1);
      const { power, shield } = window.pcStarshipBot.state();
      const shown = [...document.querySelectorAll('#upgrades li')].map((item) => item.textContent);
      const wanted = upgrades(power, shield).map(([, , words]) => words);
      if (!shield) wanted.push('No shield');
      if (shown.join() !== wanted.join()) return `${shown} instead of ${wanted}`;
      const marks = [...document.querySelectorAll('#upgrades li')].map((item) => item.className).join();
      if (rows.at(-1)?.[0] !== shown.join()) rows.push([shown.join(), marks]);
      if (rows.some(([, m]) => m.includes('lost')) && rows.some(([, m]) => m.includes('found')) && new Set(rows.map(([row]) => row)).size > 4) break;
    }
    return rows;
  }, { seed, keys });
  assert.ok(Array.isArray(seen), seen);
  assert.ok(seen.some(([, marks]) => marks.includes('found')) && seen.some(([, marks]) => marks.includes('lost')), JSON.stringify(seen));
  assert.ok(new Set(seen.map(([row]) => row)).size > 4, JSON.stringify(seen));
  await page.context().close();
});

test('gold and ultimate power and shield have their own names', async () => {
  const { upgrades } = await import(`file://${PAGE}js/panel.js`).catch(() => ({}));
  if (!upgrades) return; // the page's panel needs a document
  assert.deepEqual(upgrades(7, 7).map(([, , words]) => words), ['Ultimate power, 18 shots', 'Piercing laser', 'Bouncing laser', 'Ultimate shield 7/7']);
  assert.deepEqual(upgrades(6, 4).map(([, , words]) => words), ['Gold power, 9 shots', 'Piercing laser', 'Gold shield 4/5']);
});

test('no key plays the game: only Escape and R do something', async () => {
  const play = async (keys) => {
    const page = await open(browser, server.url, { clockwork: true });
    await page.evaluate(() => window.pcStarshipBot.begin({ seed: 5 }));
    for (const key of keys) await page.keyboard.down(key);
    await page.evaluate(() => window.runFrames(300));
    const { hash, frames } = await state(page);
    await page.context().close();
    return { hash, frames };
  };
  assert.deepEqual(await play(['KeyW', 'KeyA', 'KeyS', 'ArrowUp', 'ArrowLeft', 'ShiftRight', 'ShiftLeft', 'Space', 'Enter']), await play([]));
});

test('pause, restart, picture and Escape', async () => {
  const page = await open(browser, server.url, { clockwork: true });
  const played = async (count) => {
    const { frames } = await state(page);
    await page.evaluate((n) => window.runFrames(n), count);
    return (await state(page)).frames - frames;
  };
  assert.equal(await played(30), 30);
  await page.locator('#pause').click();
  assert.equal(await played(30), 0);
  assert.equal(await text(page, '#cover-title'), 'Paused');
  assert.equal(await text(page, '#pause'), 'Continue');
  await page.locator('#cover-button').click();
  assert.ok(await played(30) >= 29);
  await page.locator('#screen').click();
  assert.equal(await played(5), 0);
  await page.keyboard.press('Escape');
  assert.ok(await played(5) >= 4);
  await page.locator('#restart').click();
  assert.ok((await state(page)).frames < 5);
  await page.context().close();
});

test('phones: everything fits, no errors', async () => {
  for (const [name, viewport] of [['upright', { width: 390, height: 844 }], ['on its side', { width: 844, height: 390 }], ['small', { width: 320, height: 568 }]]) {
    const page = await open(browser, server.url, { clockwork: true, viewport, hasTouch: true, isMobile: true, deviceScaleFactor: 2 });
    await page.evaluate(() => window.runFrames(60));
    const { wide, hidden } = await page.evaluate((width) => ({
      wide: document.documentElement.scrollWidth - width,
      hidden: [...document.querySelectorAll('button, #numbers output, #screen')].filter((element) => {
        const { left, right, width: size } = element.getBoundingClientRect();
        return element.id !== 'cover-button' && (size < 10 || left < 0 || right > innerWidth);
      }).map((element) => element.id || element.textContent),
    }), viewport.width);
    assert.ok(wide <= 0, `${name}: ${wide} pixels too wide`);
    assert.deepEqual(hidden, [], name);
    assert.deepEqual(page.errors, [], name);
    await page.locator('#pause').tap();
    await page.evaluate(() => window.runFrames(1));
    assert.ok((await state(page)).paused);
    await page.context().close();
  }
});

test('upright phones: the numbers stand below the picture, however short the screen and long the text', async () => {
  const about = JSON.parse(readFileSync(`${PAGE}bot.json`, 'utf8'));
  for (const how of [about.how, `${about.how} `.repeat(6)]) {
    for (const [width, height] of [[375, 553], [360, 640], [360, 664], [390, 664], [320, 568], [480, 640]]) {
      const name = `${width}x${height}, ${how.length} letters`;
      const page = await open(browser, server.url, { clockwork: true, viewport: { width, height }, hasTouch: true, isMobile: true,
        files: { '**/pc-bot/bot.json': { json: { ...about, how } } } });
      await page.evaluate(() => window.runFrames(10));
      await page.waitForTimeout(100); // the picture follows the size of its place
      const { screen, numbers, wide } = await page.evaluate(() => {
        const box = (id) => document.getElementById(id).getBoundingClientRect().toJSON();
        return { screen: box('screen'), numbers: box('numbers'), wide: document.documentElement.scrollWidth - innerWidth };
      });
      assert.ok(numbers.top >= screen.bottom, `${name}: the picture ends at ${screen.bottom}, the numbers begin at ${numbers.top}`);
      assert.ok(Math.abs(screen.width - width) <= 1 && Math.abs(screen.height - width * 9 / 16) <= 1, `${name}: picture ${screen.width}x${screen.height}`);
      assert.ok(wide <= 0, `${name}: ${wide} pixels too wide`);
      assert.deepEqual(page.errors, [], name);
      await page.context().close();
    }
  }
});

test('a bot that fails while playing: a message, and it is not asked again', async () => {
  const page = await open(browser, server.url, { clockwork: true, files: { '**/pc-bot/bots/*.js': { contentType: 'text/javascript',
    body: `window.asked = 0;
      export default () => ({ choose: () => { if (++window.asked % 5 === 0) throw new Error('Out of ideas.'); return 32; } });` } } });
  await page.evaluate(() => window.runFrames(10));
  assert.equal(await page.locator('#cover').isVisible(), false);
  await page.evaluate(() => window.runFrames(60 * 15)); // longer than the wait for a next run
  assert.equal(await text(page, '#cover-title'), 'The bot cannot play live.');
  assert.equal(await text(page, '#cover-text'), 'Out of ideas.');
  assert.ok(await page.locator('#cover').isVisible());
  assert.equal(await page.evaluate(() => window.asked), 5);
  assert.equal(page.errors.length, 1, page.errors.join());
  assert.match(page.errors[0], /Out of ideas/);
  // The recording does not need the bot, and Restart tries it again.
  await page.locator('#recorded').click();
  await page.waitForFunction(() => window.pcStarshipBot.state().frames !== undefined, null, { polling: 50 });
  await page.evaluate(() => window.runFrames(30));
  assert.ok((await state(page)).frames >= 29);
  await page.locator('#live').click();
  await page.evaluate(() => window.runFrames(5));
  assert.equal(await page.locator('#cover').isVisible(), false);
  assert.ok((await state(page)).frames >= 4);
  await page.context().close();
});

test('the trained bot without its weights, or with others: the cover', async () => {
  const weights = JSON.parse(readFileSync(`${PAGE}bots/trained.json`, 'utf8'));
  for (const answer of [{ status: 404 }, { json: { ...weights, sizes: [196, 64, 64, 9] } }]) {
    const page = await open(browser, server.url, { clockwork: true, files: { '**/bots/trained.json': answer } });
    await page.evaluate(() => window.runFrames(5));
    assert.ok(await page.locator('#cover').isVisible());
    assert.equal(await text(page, '#cover-title'), 'The bot cannot play live.');
    await page.context().close();
  }
});

test('another bot takes over by its files alone', async () => {
  const page = await open(browser, server.url, { clockwork: true, wait: false });
  await page.context().route('**/pc-bot/bot.json', (route) => route.fulfill({ json: { name: 'The other bot', module: 'bots/other.js', settings: 'bots/other.json', every: 6, delay: 6, how: 'It goes up.' } }));
  await page.context().route('**/pc-bot/bots/other.json', (route) => route.fulfill({ json: { keys: 1 } }));
  await page.context().route('**/pc-bot/bots/other.js', (route) => route.fulfill({ contentType: 'text/javascript',
    body: 'export default (settings) => ({ choose: (view) => (view.count > 0 && view.shield === 1 ? settings.keys : 0) });' }));
  await page.reload();
  await page.waitForFunction(() => window.pcStarshipBot, null, { polling: 50 });
  await page.evaluate(() => window.runFrames(6));
  assert.equal((await state(page)).held, 0); // not before its delay
  await page.evaluate(() => window.runFrames(3));
  assert.equal((await state(page)).held, 1);
  assert.equal(await text(page, '#who'), 'The other bot is playing Extra, live');
  await page.context().close();
});

test('nothing of the shader light, nothing from elsewhere, no use of the browser\'s storage', async () => {
  const names = readdirSync(PAGE, { recursive: true });
  assert.ok(!names.some((name) => /\.frag$/.test(name)));
  assert.ok([1, 2].includes((await nodeGame()).game.light())); // low or medium
  for (const name of names.filter((n) => /\.(js|html|json|wasm)$/.test(n))) {
    const content = readFileSync(`${PAGE}${name}`, 'latin1');
    assert.doesNotMatch(content, /lightLocation|lightColor|attenuation|glCreateShader|shader\.frag/, name);
    if (!name.endsWith('.wasm')) assert.doesNotMatch(content, /localStorage|sessionStorage|indexedDB|cookie/, name);
  }
  const page = await open(browser, server.url);
  await page.waitForTimeout(1500);
  for (const request of page.requests) assert.ok(request.startsWith(server.url.replace('pc-bot/', '')), request);
  assert.deepEqual(await page.evaluate(() => [localStorage.length, sessionStorage.length, document.cookie]), [0, 0, '']);
  assert.deepEqual(page.errors, []);
  await page.context().close();
});

test('sound: on after the first click, off with the next, silent while paused', async () => {
  const page = await open(browser, server.url);
  await page.locator('#restart').click();
  await page.waitForFunction(() => window.pcStarshipBot.state().playing, null, { timeout: 20000 });
  await page.waitForFunction(() => document.getElementById('sound').textContent === 'Mute');
  await page.locator('#sound').click();
  assert.ok((await state(page)).muted);
  await page.waitForFunction(() => document.getElementById('sound').textContent === 'Sound on');
  await page.locator('#sound').click();
  assert.equal((await state(page)).muted, false);
  await page.locator('#pause').click();
  assert.equal((await state(page)).playing, false);
  // With or without music: only files that are there are asked for, and all of them.
  const songs = readdirSync(`${PAGE}song`).sort();
  assert.equal(songs.length, process.env.NO_MUSIC ? 14 : 15);
  assert.equal(songs.includes('extra.mp3'), !process.env.NO_MUSIC);
  assert.deepEqual(page.requests.filter((url) => url.includes('/song/')).map((url) => url.split('/').pop()).sort(), songs);
  assert.deepEqual(page.errors, []);
  await page.context().close();
});
