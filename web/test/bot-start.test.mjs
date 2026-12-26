// The first seconds of every run on the bot page: a visitor must see the game moving, never a black picture.

import assert from 'node:assert/strict';
import { after, before, test } from 'node:test';
import { openBot, playUntil, shortRecording, showRecording, state } from './bot.helper.mjs';
import { launch, serve, stat } from './helper.mjs';

const MOST_WAIT = 2000; // milliseconds until the game is seen moving
// A computer too busy to refresh the screen this often in that time gets as long as it needs for it. The page has no part
// in that; a page that leaves the picture black still does so after this many refreshes.
const REFRESHES = 12;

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

// Runs in the page before it starts: looks at the pixels of every picture right after it was drawn, in real time. Right
// after is when the function that drew it is done, whether that was for a frame or for a change of size: once the browser
// has shown a picture it empties the canvas's memory, so a look in the next frame finds black where the screen has none.
function watchPictures() {
  window.pictures = [];
  window.refreshes = [];
  let changed = null;
  function look() {
    const gl = changed;
    changed = null;
    const { drawingBufferWidth: width, drawingBufferHeight: height } = gl;
    const pixels = new Uint8Array(width * height * 4);
    gl.readPixels(0, 0, width, height, gl.RGBA, gl.UNSIGNED_BYTE, pixels);
    let lit = 0;
    let sum = 0;
    for (let i = 0; i < pixels.length; i += 4) {
      const brightest = Math.max(pixels[i], pixels[i + 1], pixels[i + 2]);
      if (brightest > 40) lit++;
      sum = (sum * 31 + brightest) % 4294967296;
    }
    window.pictures.push({ at: performance.now(), lit: lit / (width * height), sum });
  }
  function change(gl) {
    if (!changed) queueMicrotask(look);
    changed = gl;
  }
  for (const name of ['clear', 'drawElements']) {
    const draw = WebGLRenderingContext.prototype[name];
    WebGLRenderingContext.prototype[name] = function (...args) {
      draw.apply(this, args);
      change(this);
    };
  }
  // A new size makes the canvas black until something is drawn again.
  for (const name of ['width', 'height']) {
    const { get, set } = Object.getOwnPropertyDescriptor(HTMLCanvasElement.prototype, name);
    Object.defineProperty(HTMLCanvasElement.prototype, name, {
      get,
      set(value) {
        set.call(this, value);
        change(this.getContext('webgl'));
      },
    });
  }
  const { requestAnimationFrame: real } = window;
  window.requestAnimationFrame = (callback) => real((time) => {
    callback(time);
    window.refreshes.push(performance.now());
  });
}

// Two different pictures of the game, both not black, within the time.
async function seesTheGameMove(page, from, what) {
  const until = await page.waitForFunction(([start, wait, refreshes]) => {
    const enough = window.refreshes.filter((at) => at > start)[refreshes - 1];
    return performance.now() > start + wait && enough && Math.max(start + wait, enough);
  }, [from, MOST_WAIT, REFRESHES], { polling: 50 }).then((handle) => handle.jsonValue());
  const pictures = await page.evaluate(([start, end]) => window.pictures.filter(({ at }) => at > start && at <= end), [from, until]);
  assert.ok(pictures.length, `${what}: no picture at all in ${Math.round(until - from)} ms`);
  for (const { lit, at } of pictures) assert.ok(lit > 0.3, `${what}: a black picture after ${Math.round(at - from)} ms`);
  assert.ok(new Set(pictures.map(({ sum }) => sum)).size >= 2, `${what}: the picture does not move`);
}

for (const [name, rate] of [['', 1], [' on a processor 6 times as slow', 6]]) {
  test(`the game is seen moving at once: on a visit, restart, after a death and in the replay${name}`, async () => {
    const context = await browser.newContext({ viewport: { width: 480, height: 270 } });
    const page = await context.newPage();
    await page.addInitScript(watchPictures);
    // When the page has everything it needs; how long loading takes is up to the network and the computer.
    await page.addInitScript(() => {
      let bot;
      Object.defineProperty(window, 'pixelStarshipBot', {
        get: () => bot,
        set: (value) => {
          bot = value;
          window.ready = performance.now();
        },
      });
    });
    const devtools = await context.newCDPSession(page);
    await devtools.send('Emulation.setCPUThrottlingRate', { rate });
    await page.goto(`${server.url}bot/`);
    await page.waitForFunction(() => window.ready, null, { polling: 50 });
    await seesTheGameMove(page, await page.evaluate(() => window.ready), 'visit');

    const click = (id) => page.evaluate((button) => {
      const now = performance.now();
      document.getElementById(button).click();
      return now;
    }, id);
    await seesTheGameMove(page, await click('restart'), 'restart');

    // A bot that never moves, with no upgrades, is soon hit.
    await page.evaluate(async (save) => {
      const { BotKeys } = await import(new URL('js/run.js', location.href));
      const { read } = BotKeys.prototype;
      BotKeys.prototype.read = () => [0, 0, 0];
      window.pixelStarshipBot.begin({ seed: 11, stat: save, skip: false });
      window.wakeUp = () => { BotKeys.prototype.read = read; };
    }, stat());
    await page.waitForFunction(() => window.pixelStarshipBot.state().over, null, { polling: 50 });
    await page.evaluate(() => window.wakeUp());
    await page.waitForFunction(() => !document.getElementById('cover-button').hidden, null, { polling: 50 });
    await seesTheGameMove(page, await click('cover-button'), 'after a death');

    await seesTheGameMove(page, await click('recorded'), 'replay');
    await context.close();
  });
}

test('a long wait before the first frame, or in the background, does not stop the pictures', async () => {
  const game = await openBot(browser, server);
  await game.page.evaluate(async () => {
    // A quick computer would be through the quiet start before the test has looked twice. So each frame takes half a
    // millisecond at least: in the second that the page may play here that is far too little to get through.
    const { Run } = await import(new URL('js/run.js', location.href));
    const { tick } = Run.prototype;
    Run.prototype.tick = function (draw) {
      const until = performance.now() + 0.5;
      tick.call(this, draw);
      while (performance.now() < until);
    };
    window.drawn = 0;
    const { drawElements } = WebGLRenderingContext.prototype;
    WebGLRenderingContext.prototype.drawElements = function (...args) {
      window.drawn++;
      drawElements.apply(this, args);
    };
  });
  const pictures = async (frames) => {
    await game.page.evaluate(() => { window.drawn = 0; });
    await game.frames(frames);
    return game.page.evaluate(() => window.drawn);
  };
  for (const what of ['loading', 'in the background']) {
    await game.refreshRate(0.1); // one frame, 10 seconds after the last
    await game.frames(1);
    await game.refreshRate(60);
    assert.ok(await pictures(30) >= 5, `${what}: hardly a picture in half a second`);
    assert.ok((await state(game)).skipping, 'this is about the time while it skips');
  }
  await game.close();
});

for (const [name, date] of [['on a normal day', '2026-06-15T12:00:00'], ['on Halloween', '2026-10-31T12:00:00']]) {
  test(`the pictures the page leaves out are never drawn, ${name}`, async () => {
    const game = await openBot(browser, server, { date });
    await game.page.evaluate(() => {
      window.checked = 0;
      window.missing = 0;
      const { bufferSubData } = WebGLRenderingContext.prototype;
      WebGLRenderingContext.prototype.bufferSubData = function (target, offset, corners) {
        // Eight numbers for each corner, the third is the place in the big texture. Its empty edge is 2 of 1024 wide.
        for (let i = 2; i < corners.length; i += 8) {
          window.checked++;
          if (corners[i] < 1.5 / 1024) window.missing++;
        }
        bufferSubData.call(this, target, offset, corners);
      };
    });
    await playUntil(game, ({ score, over }) => over || score > 9000);
    await shortRecording(game);
    await showRecording(game);
    await playUntil(game, ({ over }) => over); // with the explosion
    const { checked, missing } = await game.page.evaluate(() => ({ checked: window.checked, missing: window.missing }));
    assert.ok(checked > 10000, `only ${checked} corners`);
    assert.equal(missing, 0);
    assert.deepEqual(game.errors, []);
    await game.close();
  });
}
