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

// The widest the score row gets: a 7 digit score, a time over an hour, ten shield pips, every key lit. The running game would overwrite it,
// so the width is measured in the same turn.
const WIDEST = `
  document.getElementById('score').textContent = '9,999,999';
  document.getElementById('time').textContent = '12:59:59';
  document.getElementById('shield').replaceChildren(...Array.from({ length: 10 }, () => Object.assign(document.createElement('i'), { className: 'on' })));
  document.querySelectorAll('#keys i').forEach((key) => key.classList.add('on'));
`;
const widest = (page) => page.evaluate((code) => {
  new Function(code)();
  const box = document.getElementById('numbers').getBoundingClientRect();
  const right = Math.max(...[...document.querySelectorAll('#numbers *')].map((e) => e.getBoundingClientRect().right));
  return { right, wide: document.documentElement.scrollWidth - innerWidth, width: innerWidth, box: box.right };
}, WIDEST);

const setTexts = (page, long) => page.evaluate((text) => {
  document.getElementById('how').textContent = text.how;
  document.getElementById('note').textContent = text.note;
  document.getElementById('who').textContent = text.who;
}, long ? { how: LONG, note: LONG, who: 'A bot is playing, live' } : { how: 'Short.', note: '', who: 'A bot is playing' });

// What a visitor can reach: the score row below the picture, and the end of the page by scrolling.
async function check(page, name) {
  const { stage, screen, numbers, shown, last, wide } = await page.evaluate(async () => {
    const box = (id) => document.getElementById(id).getBoundingClientRect().toJSON();
    // The game fills in the upgrades and pictures while it loads and the page grows: scroll to the end until it stays there.
    for (let i = 0, was = -1; i < 40 && was !== document.documentElement.scrollHeight; i++) {
      was = document.documentElement.scrollHeight;
      window.scrollTo(0, 1e6);
      await new Promise((done) => setTimeout(done, 50));
    }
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
  const full = await widest(page);
  assert.ok(full.right <= full.width + 0.5, `${name}: with the widest content the row ends at ${full.right} in a ${full.width} pixel window`);
  assert.ok(full.wide <= 0, `${name}: with the widest content the page is ${full.wide} pixels too wide`);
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
