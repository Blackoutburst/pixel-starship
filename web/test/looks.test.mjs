// What every ship, shield and colour looks like in a run.

import assert from 'node:assert/strict';
import { after, before, test } from 'node:test';
import { launch, open, serve, stat } from './helper.mjs';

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

async function reload(game) {
  await game.page.reload();
  await game.page.waitForFunction(() => window.pixelStarship, null, { polling: 50 });
  await game.frames(10);
}

// The ship at the start of a run, as a picture.
async function look(game, ship) {
  await game.page.evaluate((file) => localStorage.setItem('pixel-starship/ship', file), ship);
  await reload(game);
  await game.play();
  const [x, y] = await game.at(960 - 70, 473 - 70);
  const [right, bottom] = await game.at(960 + 205, 473 + 205);
  return (await game.screenshot({ clip: { x, y, width: right - x, height: bottom - y } })).toString('base64');
}

// lazer, body, shield, colour
for (const [what, count, ship] of [
  ['ships', 9, (i) => `0 ${i} 0 0`],
  ['shields', 6, (i) => `0 0 ${i} 0`],
  ['colours', 8, (i) => `0 0 0 ${i}`],
]) {
  test(`all ${count} ${what} look different in a run`, async () => {
    const game = await open(browser, server.url, { files: { stat: stat({ shield: 5 }) } });
    const pictures = new Set();
    for (let i = 0; i < count; i++) pictures.add(await look(game, ship(i)));
    assert.equal(pictures.size, count);
    await game.close();
  });
}
