// The shop, everything it sells, and what is still there after a reload.

import assert from 'node:assert/strict';
import { after, before, test } from 'node:test';
import { BUTTONS, launch, open, serve } from './helper.mjs';

const ROW = 240; // a shop row is an eighth of the screen's width high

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

test('upgrades cost what they did, and everything survives a reload', async () => {
  const game = await open(browser, server.url, { files: { score: '4321 100000 2000 777.0' } });
  await game.frames(10);
  await game.click(...BUTTONS.shop);
  assert.equal((await game.state()).inShop, true);

  let coins = 100000;
  let crystals = 2000;
  const buy = async (row, price, price2) => {
    await game.click(450, row * ROW + 120);
    const state = await game.state();
    assert.deepEqual([state.coins, state.crystals], [coins -= price, crystals -= price2], `row ${row}`);
  };
  await buy(0, 500, 0);
  await buy(0, 1000, 0);
  await buy(0, 1500, 0);
  await buy(0, 2000, 20);
  await buy(1, 300, 0);
  await buy(1, 600, 0);
  await buy(2, 5000, 100);
  await buy(2, 0, 0); // already at its highest level
  await buy(3, 9500, 150);
  await buy(3, 19000, 300);
  await game.drag([450, 1000], [450, 1000 - 2 * ROW]);
  await buy(2, 12000, 100); // piercing laser, now third from the top
  await buy(3, 20000, 70); // coin magnet
  await game.click(...BUTTONS.shopBack);
  assert.equal((await game.state()).inShop, false);

  await reload(game);
  const state = await game.state();
  assert.deepEqual([state.highscore, state.coins, state.crystals], [4321, coins, crystals]);
  assert.match(await game.saved('stat'), /^5 2 1 2 1 1 /);
  await game.play();
  assert.equal((await game.state()).ship.shield, 2);
  assert.deepEqual(game.errors, []);
  await game.close();
});

test('too poor to buy', async () => {
  const game = await open(browser, server.url, { files: { score: '0 499 0 0.0' } });
  await game.frames(10);
  await game.click(...BUTTONS.shop);
  await game.click(450, 120);
  assert.equal((await game.state()).coins, 499);
  await game.close();
});

test('every laser, shield, ship and colour can be bought and used', async () => {
  const game = await open(browser, server.url, { files: { score: '0 100000 0 0.0' } });
  await game.frames(10);
  await game.click(...BUTTONS.shop);
  await game.click(...BUTTONS.visual);
  const prices = { lazer: [0, 1000, 1000], shield: [0, 3000, 3000, 3000, 3000, 3000], body: [0, ...Array(8).fill(5000)], color: [0, ...Array(7).fill(500)] };
  let coins = 100000;
  const used = { lazer: 0, body: 0, shield: 0, color: 0 };
  for (const [kind, list] of Object.entries(prices)) {
    for (const [i, price] of list.entries()) {
      await game.click(450, 120); // the row at the top
      used[kind] = i;
      coins -= price;
      assert.equal(await game.saved('ship'), Object.values(used).join(' '), `${kind} ${i}`);
      assert.equal((await game.state()).coins, coins, `${kind} ${i}`);
      await game.drag([450, 2 * ROW - 10], [450, ROW - 10]); // the next row to the top
    }
  }
  assert.deepEqual(game.errors, []);
  await game.close();
});
