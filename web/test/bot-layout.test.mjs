// The bot page's layout in windows of every shape: on an upright phone the picture must not cover the score row.
// Only the page's boxes are looked at, so this needs no running game.

import assert from 'node:assert/strict';
import { after, before, test } from 'node:test';
import { launch, serve } from './helper.mjs';

const UPRIGHT = [[320, 568], [360, 640], [360, 664], [375, 553], [390, 664], [390, 844], [412, 732], [480, 640]];
const LONG = 'It sees only what is on the screen and takes the best of nine directions every tenth of a second. '.repeat(6);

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

async function open(viewport, mobile = true) {
  const context = await browser.newContext({ viewport, hasTouch: mobile, isMobile: mobile });
  const page = await context.newPage();
  await page.goto(`${server.url}bot/`);
  await page.waitForSelector('#numbers');
  await page.waitForTimeout(200);
  return page;
}

const setTexts = (page, long) => page.evaluate((text) => {
  document.getElementById('how').textContent = text.how;
  document.getElementById('note').textContent = text.note;
  document.getElementById('who').textContent = text.who;
}, long ? { how: LONG, note: LONG, who: 'A bot is playing, live' } : { how: 'Short.', note: '', who: 'A bot is playing' });

// What a visitor can reach: the score row below the picture, and the end of the page by scrolling.
async function check(page, name) {
  const { stage, screen, numbers, shown, last, wide } = await page.evaluate(async () => {
    const box = (id) => document.getElementById(id).getBoundingClientRect().toJSON();
    window.scrollTo(0, 1e6);
    await new Promise((done) => setTimeout(done, 50));
    const last = document.getElementById('how').getBoundingClientRect().bottom;
    return {
      stage: box('stage'), screen: box('screen'), numbers: box('numbers'), last, wide: document.documentElement.scrollWidth - innerWidth,
      shown: document.getElementById('numbers').getBoundingClientRect().toJSON(),
    };
  });
  assert.ok(numbers.top >= stage.bottom - 0.5, `${name}: the picture ends at ${stage.bottom}, the score row begins at ${numbers.top}`);
  assert.ok(numbers.top >= screen.bottom - 0.5, `${name}: the canvas ends at ${screen.bottom}, the score row begins at ${numbers.top}`);
  assert.ok(last <= await page.evaluate(() => innerHeight) + 1, `${name}: the end of the page is out of reach (${last})`);
  assert.ok(wide <= 0, `${name}: ${wide} pixels too wide`);
  assert.ok(shown.height > 0);
}

test('upright phones: the score row stands below the picture, fresh and after a resize', async () => {
  for (const long of [false, true]) {
    for (const [width, height] of UPRIGHT) {
      const fresh = await open({ width, height });
      await setTexts(fresh, long);
      await check(fresh, `fresh ${width}x${height}${long ? ', long' : ''}`);
      await fresh.context().close();

      const resized = await open({ width: 1280, height: 800 }, false);
      await resized.setViewportSize({ width, height });
      await setTexts(resized, long);
      await resized.waitForTimeout(100);
      await check(resized, `resized ${width}x${height}${long ? ', long' : ''}`);
      await resized.context().close();
    }
  }
});

// Wider than high, narrower than a phone on its side: every button must lie inside the window.
test('windows a little wider than high: no button is cut off at the right', async () => {
  for (const [width, height] of [[600, 590], [640, 600], [660, 560], [560, 540]]) {
    const page = await open({ width, height }, false);
    const { right, wide } = await page.evaluate(() => ({
      right: Math.max(...[...document.querySelectorAll('button:not([hidden])')].filter((b) => b.offsetParent).map((b) => b.getBoundingClientRect().right)),
      wide: document.documentElement.scrollWidth - innerWidth,
    }));
    assert.ok(right <= width + 0.5, `${width}x${height}: a button ends at ${right}`);
    assert.ok(wide <= 0, `${width}x${height}: ${wide} pixels too wide`);
    await page.context().close();
  }
});
