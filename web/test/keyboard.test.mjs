// Steering with the keyboard.

import assert from 'node:assert/strict';
import { after, before, test } from 'node:test';
import { launch, open, serve, stat } from './helper.mjs';

// 600 pixels per second on a 1080 pixel high screen.
const SPEED = 600;
const FILES = { stat: stat({ shield: 10 }), config: '0 false' };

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

async function playing(options = {}) {
  const game = await open(browser, server.url, { files: FILES, ...options });
  await game.play();
  return game;
}

// How far the ship goes while the keys are held.
async function moved(game, keys, seconds) {
  const from = (await game.state()).ship;
  for (const key of keys) await game.page.keyboard.down(key);
  await game.run(seconds);
  for (const key of keys) await game.page.keyboard.up(key);
  const to = (await game.state()).ship;
  await game.run(0.2);
  const later = (await game.state()).ship;
  assert.deepEqual([later.x, later.y], [to.x, to.y], 'the ship stops at once');
  return [to.x - from.x, to.y - from.y].map(Math.round);
}

test('one fixed speed per axis, half with left Shift, opposite keys cancel', async () => {
  const game = await playing();
  const s = SPEED / 5;
  assert.deepEqual(await moved(game, ['KeyD'], 0.2), [s, 0]);
  assert.deepEqual(await moved(game, ['KeyA'], 0.2), [-s, 0]);
  assert.deepEqual(await moved(game, ['KeyS'], 0.2), [0, s]);
  assert.deepEqual(await moved(game, ['KeyW'], 0.2), [0, -s]);
  assert.deepEqual(await moved(game, ['ArrowRight', 'ArrowDown'], 0.2), [s, s], 'both axes at full speed');
  assert.deepEqual(await moved(game, ['ArrowLeft', 'ArrowUp'], 0.2), [-s, -s]);
  assert.deepEqual(await moved(game, ['KeyD', 'ArrowRight'], 0.2), [s, 0], 'two keys for one way are not faster');
  assert.deepEqual(await moved(game, ['ShiftLeft', 'KeyA'], 0.2), [-s / 2, 0]);
  assert.deepEqual(await moved(game, ['ShiftRight', 'KeyA'], 0.2), [-s, 0]);
  assert.deepEqual(await moved(game, ['KeyA', 'KeyD'], 0.2), [0, 0]);
  assert.deepEqual(await moved(game, ['KeyW', 'ArrowDown', 'KeyD'], 0.2), [s, 0]);
  await game.close();
});

test('ZQSD on an AZERTY keyboard are the same keys', async () => {
  const game = await playing();
  for (const [key, code, right, down] of [['z', 'KeyW', 0, -1], ['q', 'KeyA', -1, 0], ['s', 'KeyS', 0, 1], ['d', 'KeyD', 1, 0]]) {
    const from = (await game.state()).ship;
    const press = (type) => game.page.evaluate(([t, k, c]) => {
      window.dispatchEvent(new KeyboardEvent(t, { key: k, code: c, bubbles: true, cancelable: true }));
    }, [type, key, code]);
    await press('keydown');
    await game.frames(6);
    await press('keyup');
    const to = (await game.state()).ship;
    assert.deepEqual([to.x - from.x, to.y - from.y].map(Math.round), [60 * right, 60 * down], key);
  }
  await game.close();
});

test('the ship stays inside the screen and leaves the edge at once', async () => {
  const game = await playing();
  for (const [keys, back, x, y] of [
    [['KeyD', 'KeyS'], ['KeyA', 'KeyW'], 1920 - 135, 1080 - 135],
    [['KeyA', 'KeyW'], ['KeyD', 'KeyS'], 0, 0],
  ]) {
    await moved(game, keys, 3.5);
    const { ship } = await game.state();
    assert.deepEqual([ship.x, ship.y], [x, y]);
    const [dx, dy] = await moved(game, back, 0.1);
    assert.deepEqual([Math.abs(dx), Math.abs(dy)], [60, 60]);
  }
  await game.close();
});

test('no key stays stuck when the window loses focus', async () => {
  const game = await playing();
  await game.page.keyboard.down('KeyD');
  await game.frames(5);
  await game.page.evaluate(() => window.dispatchEvent(new Event('blur')));
  const { ship } = await game.state();
  await game.run(0.5);
  assert.equal((await game.state()).ship.x, ship.x);
  await game.close();
});

test('Escape pauses and resumes, R restarts after death only', async () => {
  const game = await playing({ files: { config: '0 false' } });
  await game.page.keyboard.press('KeyR');
  await game.frames(5);
  assert.ok((await game.state()).score > 10, 'R does nothing during a run');
  await game.page.keyboard.press('Escape');
  await game.frames(5);
  const paused = await game.state();
  assert.equal(paused.pause, true);
  await game.page.keyboard.down('KeyD');
  await game.run(0.5);
  await game.page.keyboard.up('KeyD');
  assert.deepEqual(await game.state(), paused, 'the ship stays where it is while paused');
  await game.page.keyboard.press('Escape');
  await game.frames(5);
  assert.equal((await game.state()).pause, false);
  for (let i = 0; i < 120 && !(await game.state()).dead; i++) await game.run(1);
  await game.page.keyboard.press('Escape');
  await game.frames(2);
  assert.equal((await game.state()).pause, false, 'Escape does nothing on the death screen');
  await game.page.keyboard.press('KeyR');
  await game.frames(5);
  const state = await game.state();
  assert.equal(state.dead, false);
  assert.ok(state.score < 10);
  assert.equal(state.ship.x, 960);
  await game.close();
});

test('keyboard and drag can be mixed without a jump', async () => {
  const game = await playing();
  const { page } = game;
  const near = async (x, y, what) => {
    const { ship } = await game.state();
    assert.ok(Math.abs(ship.x - x) <= 3 && Math.abs(ship.y - y) <= 3, `${what}: ${ship.x},${ship.y} instead of ${x},${y}`);
  };
  const { ship } = await game.state();
  let { x, y } = ship;

  // Keys, then a drag that starts far from the ship.
  await page.keyboard.down('KeyD');
  await game.frames(10);
  await page.keyboard.up('KeyD');
  await near(x += 100, y, 'keys');
  await page.mouse.move(...await game.at(300, 900));
  await page.mouse.down();
  await page.mouse.move(...await game.at(400, 800));
  await game.frames(3);
  await near(x += 100, y -= 100, 'drag after keys');

  // Keys while the button is held, then the drag goes on.
  await page.keyboard.down('KeyS');
  await game.frames(10);
  await near(x, y += 100, 'keys during a drag');
  await page.mouse.move(...await game.at(450, 800));
  await game.frames(1);
  await near(x += 50, y += 10, 'both at once');
  await page.keyboard.up('KeyS');
  await page.mouse.move(...await game.at(500, 800));
  await game.frames(3);
  await near(x += 50, y, 'drag goes on after the keys');

  // Escape during a drag: letting go must not click the pause menu, and nothing jumps afterwards.
  await page.mouse.move(...await game.at(960, 540));
  await game.frames(2);
  const held = (await game.state()).ship;
  await page.keyboard.press('Escape');
  await game.frames(10);
  await page.mouse.up();
  await game.frames(10);
  assert.equal((await game.state()).pause, true, 'the released drag did not press Continue');
  await page.keyboard.press('Escape');
  await page.keyboard.down('KeyA');
  await game.frames(5);
  await page.keyboard.up('KeyA');
  await near(held.x - 50, held.y, 'after the pause');
  await game.close();
});

test('the page does not scroll and shortcuts stay with the browser', async () => {
  const game = await playing();
  const result = await game.page.evaluate(() => {
    const press = (code, modifiers = {}) => {
      const event = new KeyboardEvent('keydown', { code, cancelable: true, bubbles: true, ...modifiers });
      window.dispatchEvent(event);
      return event.defaultPrevented;
    };
    return {
      arrows: ['ArrowUp', 'ArrowDown', 'ArrowLeft', 'ArrowRight'].map((code) => press(code)),
      shortcuts: [press('KeyR', { ctrlKey: true }), press('KeyS', { metaKey: true }), press('F5')],
    };
  });
  assert.deepEqual(result, { arrows: [true, true, true, true], shortcuts: [false, false, false] });
  for (const key of ['Space', 'PageDown', 'End', 'ArrowDown']) await game.page.keyboard.press(key);
  await game.page.mouse.wheel(0, 500);
  assert.deepEqual(await game.page.evaluate(() => [scrollX, scrollY]), [0, 0]);
  await game.close();
});
