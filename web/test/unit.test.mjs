// The page's own parts, without a browser.

import assert from 'node:assert/strict';
import { test } from 'node:test';
import { Keyboard } from '../src/main/webapp/js/keyboard.js';
import { Ticks } from '../src/main/webapp/js/ticks.js';
import { CANCEL, DOWN, MOVE, Touch, UP } from '../src/main/webapp/js/touch.js';

function ticksIn(seconds, hz, round = (time) => time) {
  const ticks = new Ticks();
  const perFrame = [];
  for (let i = 0; i <= seconds * hz; i++) perFrame.push(ticks.frame(round(i * 1000 / hz)));
  return { total: perFrame.reduce((a, b) => a + b), perFrame };
}

test('there are 60 ticks per second at every refresh rate', () => {
  for (const hz of [24, 30, 50, 59.94, 60, 75, 90, 120, 144, 165, 240]) {
    const { total } = ticksIn(60, hz);
    assert.ok(Math.abs(total - 3600) <= 2, `${hz} Hz: ${total} ticks in a minute`);
  }
});

test('a 60 Hz screen gets exactly one tick per frame, even when the browser rounds the time', () => {
  for (const round of [(t) => t, Math.round, Math.floor, (t) => Math.round(t * 10) / 10]) {
    const { perFrame } = ticksIn(60, 60, round);
    assert.ok(perFrame.every((ticks) => ticks === 1));
  }
});

test('irregular frames keep the speed', () => {
  const ticks = new Ticks();
  let time = 0;
  let total = 0;
  for (let i = 0; time < 60000; i++) {
    total += ticks.frame(time);
    time += [4, 9, 16.6, 33, 21, 7][i % 6];
  }
  assert.ok(Math.abs(total - 3600) <= 2, `${total}`);
});

test('the game does not race after a long gap', () => {
  const ticks = new Ticks();
  ticks.frame(0);
  assert.ok(ticks.frame(60000) <= 15);
  ticks.pause();
  assert.equal(ticks.frame(120000), 1);
});

const pressed = (...codes) => {
  const keyboard = new Keyboard();
  for (const code of codes) keyboard.press(code);
  return keyboard.read();
};

test('WASD/ZQSD by position and the arrow keys point the same way', () => {
  for (const [codes, right, down] of [
    [['KeyW', 'ArrowUp'], 0, -1], [['KeyA', 'ArrowLeft'], -1, 0],
    [['KeyS', 'ArrowDown'], 0, 1], [['KeyD', 'ArrowRight'], 1, 0],
  ]) {
    for (const code of codes) assert.deepEqual(pressed(code), { right, down, slow: false });
    assert.deepEqual(pressed(...codes), { right, down, slow: false }, 'both together are not faster');
  }
  assert.deepEqual(pressed('KeyD', 'KeyS'), { right: 1, down: 1, slow: false });
});

test('opposite keys cancel out', () => {
  assert.deepEqual(pressed('KeyA', 'KeyD'), { right: 0, down: 0, slow: false });
  assert.deepEqual(pressed('KeyW', 'ArrowDown', 'KeyD'), { right: 1, down: 0, slow: false });
});

test('only the left Shift is slow', () => {
  assert.equal(pressed('KeyD', 'ShiftLeft').slow, true);
  assert.equal(pressed('KeyD', 'ShiftRight').slow, false);
});

test('a key stops at once, a quick tap counts once, and nothing sticks', () => {
  const keyboard = new Keyboard();
  keyboard.press('KeyD');
  assert.equal(keyboard.read().right, 1);
  assert.equal(keyboard.read().right, 1);
  keyboard.release('KeyD');
  assert.equal(keyboard.read().right, 0);
  keyboard.press('KeyD');
  keyboard.release('KeyD');
  assert.equal(keyboard.read().right, 1);
  assert.equal(keyboard.read().right, 0);
  keyboard.press('KeyD');
  keyboard.releaseAll();
  assert.equal(keyboard.read().right, 0);
});

test('what follows a touch waits one tick, moves are merged, other fingers are ignored', () => {
  const touch = new Touch();
  touch.down(1, 10, 10);
  touch.down(2, 900, 900);
  touch.move(1, 20, 20);
  touch.move(2, 800, 800);
  touch.move(1, 30, 30);
  assert.deepEqual(touch.read(), [{ action: DOWN, x: 10, y: 10 }]);
  assert.deepEqual(touch.read(), [{ action: MOVE, x: 30, y: 30 }]);
  touch.up(2, 0, 0);
  touch.up(1, 40, 40);
  assert.deepEqual(touch.read(), [{ action: UP, x: 40, y: 40 }]);
  touch.down(3, 1, 1);
  touch.cancel(3, 1, 1);
  assert.deepEqual([...touch.read(), ...touch.read()].map((t) => t.action), [DOWN, CANCEL]);
});
