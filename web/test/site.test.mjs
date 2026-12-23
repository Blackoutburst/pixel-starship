// The built folder: what is in it, what it loads, and the music.

import assert from 'node:assert/strict';
import { readdirSync, readFileSync, statSync } from 'node:fs';
import { join } from 'node:path';
import { after, before, test } from 'node:test';
import { BUTTONS, launch, open, serve, SITE, SUBPATH } from './helper.mjs';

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

const files = () => readdirSync(SITE, { recursive: true }).filter((file) => statSync(join(SITE, file)).isFile());

test('the built files hold no app IDs, keys, accounts, ads or Google code', () => {
  for (const file of files()) {
    assert.doesNotMatch(file, /(^|\/)(h?ad[01]|common_|googleg|abc_)/);
    if (!/\.(js|html|css|json|map|txt)$/.test(file)) continue;
    const text = readFileSync(join(SITE, file), 'utf8');
    assert.doesNotMatch(text, /ca-app-pub|AIza|googleapis|google|firebase|gms\.|doubleclick|analytics|@gmail/i, file);
  }
});

test('no address of another site is in the built files', () => {
  for (const file of files().filter((name) => /\.(js|html|css)$/.test(name))) {
    assert.doesNotMatch(readFileSync(join(SITE, file), 'utf8'), /(https?:)?\/\/[a-z0-9-]+\.[a-z]{2,}/i, file);
  }
});

test('everything is loaded from the subpath, and everything is there', async () => {
  const game = await open(browser, server.url, { music: true });
  const failed = [];
  game.page.on('response', (response) => response.ok() || failed.push(response.url()));
  await game.page.reload();
  await game.page.waitForFunction(() => window.pixelStarship, null, { polling: 50 });
  await game.play();
  await game.run(2);
  assert.deepEqual(failed, []);
  assert.deepEqual(game.requests.filter((url) => !url.startsWith(server.url)), []);
  assert.ok(new URL(server.url).pathname === SUBPATH && game.requests.length > 100);
  assert.deepEqual(game.errors, []);
  await game.close();
});

async function hears(game, expected) {
  let heard;
  for (let i = 0; i < 100; i++) {
    heard = await game.page.evaluate(() => window.pixelStarship.audible());
    if (heard.join() === expected.join()) return;
    await game.page.waitForTimeout(50);
  }
  assert.fail(`playing [${heard}] instead of [${expected}]`);
}

test('there is no sound before the first click', async () => {
  // The headless browser allows sound at any time, so this puts the block of a normal browser back: a context that
  // stays suspended until resume() is called after a click. Playwright's evaluate() would count as a click, so the page
  // reports by itself.
  const page = await browser.newPage({ viewport: { width: 480, height: 270 } });
  let heard;
  page.on('console', (entry) => {
    if (entry.text().startsWith('audible:')) heard = entry.text();
  });
  await page.addInitScript(() => {
    window.AudioContext = class extends AudioContext {
      constructor() {
        super();
        super.suspend();
      }
      resume() {
        return navigator.userActivation.hasBeenActive ? super.resume() : Promise.reject(new Error('blocked'));
      }
    };
    setInterval(() => {
      if (window.pixelStarship) console.log(`audible:${window.pixelStarship.audible()}`);
    }, 100);
  });
  const until = async (text) => {
    for (let i = 0; i < 200 && heard !== text; i++) await page.waitForTimeout(50);
    assert.equal(heard, text);
  };
  await page.goto(server.url);
  await until('audible:');
  await page.waitForTimeout(3000); // more than the tracks need to load
  assert.equal(heard, 'audible:');
  await page.mouse.click(5, 5);
  await until('audible:menu');
  await page.close();
});

test('the music follows the game and the sound button', async () => {
  const game = await open(browser, server.url, { music: true });
  await game.frames(10);
  await game.click(...BUTTONS.option);
  await hears(game, ['menu']);
  await game.click(...BUTTONS.sound);
  await hears(game, []);
  await game.click(...BUTTONS.sound);
  await hears(game, ['menu']);
  await game.click(...BUTTONS.optionsBack);
  await game.play();
  await hears(game, ['game']);
  await game.click(...BUTTONS.pause);
  await game.click(...BUTTONS.pauseExit);
  await hears(game, ['menu']);
  await game.close();
});

test('a key press starts the music too, and a muted game stays silent', async () => {
  const loud = await open(browser, server.url, { music: true });
  await loud.page.keyboard.press('KeyD');
  await hears(loud, ['menu']);
  await loud.close();
  const muted = await open(browser, server.url, { music: true, files: { config: '2 true' } });
  await muted.page.keyboard.press('KeyD');
  await muted.play();
  await muted.page.waitForTimeout(1500);
  await hears(muted, []);
  await muted.close();
});
