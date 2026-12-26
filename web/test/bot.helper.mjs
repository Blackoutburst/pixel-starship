// The page where the bot plays, for the tests.

import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import { open } from './helper.mjs';

export const json = (path) => JSON.parse(readFileSync(new URL(path, import.meta.url), 'utf8'));
export const RECORDING = json('../src/main/webapp/bot/best-run.json');
// Whole runs of the same bot in training, on a fresh save because those are short enough for a browser test.
export const FRESH = [1001, 1002, 1003].map((seed) => json(`data/training-run-fresh-${seed}.json`));

// The page's recording is hours long. This gives the page a short one instead, before it asks for it.
export const shortRecording = (game) => game.page.route('**/bot/best-run.json', (route) => route.fulfill({ json: FRESH[1] }));

export async function showRecording(game) {
  await game.page.locator('#recorded').click();
  await game.page.waitForFunction(() => window.pixelStarshipBot.state().score, null, { polling: 20 });
}

export const openBot = (browser, server, options = {}) => open(browser, `${server.url}bot/`, { ready: 'pixelStarshipBot', ...options });
export const state = (game) => game.page.evaluate(() => window.pixelStarshipBot.state());
export const text = (game, id) => game.page.locator(id).textContent();
export const covered = (game) => game.page.locator('#cover').isVisible();

// Plays at the page's highest speed until this is true of the page's state. With only 4 pictures per second the page may
// play longer for each, which saves the test most of its time.
export async function playUntil(game, done) {
  const { speed } = await state(game);
  await game.page.locator('[data-speed="64"]').click();
  await game.refreshRate(4);
  let now;
  for (let i = 0; i < 2000; i++) {
    await game.frames(1);
    now = await state(game);
    if (done(now)) break;
  }
  assert.ok(done(now), `gave up at score ${now.score}`);
  await game.refreshRate(60);
  await game.page.locator(`[data-speed="${speed}"]`).click();
  return now;
}

export const runToTheEnd = (game) => playUntil(game, ({ over }) => over);
