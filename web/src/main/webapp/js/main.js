// The page around the game: Blackout's Java code, compiled to game.js, does everything you see. This gives it a screen,
// touches, keys, music, saved files and 60 ticks per second.

import { readFile, writeFile } from './files.js';
import { Keyboard } from './keyboard.js';
import { Music } from './music.js';
import { Screen } from './screen.js';
import { Ticks } from './ticks.js';
import { Touch } from './touch.js';

// The same size as in the replaced MainActivity.java.
const GAME_WIDTH = 1920;
const GAME_HEIGHT = 1080;
const REMOVED_PICTURES = ['ad0', 'ad1', 'had0', 'had1'];

const message = document.getElementById('message');
const again = document.getElementById('again');

function fail(text, error) {
  console.error(error);
  message.textContent = `${text} ${error?.message ?? ''}`;
  message.hidden = false;
}

function start() {
  const screen = new Screen(document.getElementById('screen'), GAME_WIDTH, GAME_HEIGHT);
  const music = new Music(['menu', 'game']);
  const keyboard = new Keyboard();
  const touch = new Touch();
  const ticks = new Ticks();
  let game;
  let ended = false;

  window.pixelStarshipPlatform = {
    async run(compiledGame, pictures) {
      game = compiledGame;
      try {
        await screen.load(pictures.split(' ').filter((name) => !REMOVED_PICTURES.includes(name)));
      } catch (error) {
        fail('The game could not be loaded.', error);
        return;
      }
      game.start();
      listen();
      requestAnimationFrame(frame);
      window.pixelStarship = { state: () => JSON.parse(game.state()), audible: () => music.audible() };
    },

    // Android closed the app. A page may only close itself if a script opened it, so otherwise offer to start again.
    exit() {
      ended = true;
      music.pause('menu');
      music.pause('game');
      window.close();
      again.hidden = false;
      again.addEventListener('click', () => location.reload());
    },

    now: () => performance.now(),
    readFile,
    writeFile,
    imageWidth: (name) => screen.imageSize(name)[0],
    imageHeight: (name) => screen.imageSize(name)[1],
    createTexture: () => screen.createTexture(),
    uploadTexture: (texture, name) => screen.upload(texture, name),
    setTextureFilter: (texture, smooth) => screen.setFilter(texture, smooth),
    clear: (red, green, blue) => screen.clear(red, green, blue),
    drawQuads: (...quads) => screen.drawQuads(...quads),
    playTrack: (name) => music.play(name),
    pauseTrack: (name) => music.pause(name),
    seekTrack: (name, seconds) => music.seek(name, seconds),
  };

  function frame(time) {
    for (let left = ticks.frame(time); left > 0 && !ended; left--) {
      for (const { action, x, y } of touch.read()) game.touch(action, x, y);
      const { right, down, slow } = keyboard.read();
      game.tick(right, down, slow, left === 1);
    }
    if (!ended) requestAnimationFrame(frame);
  }

  function letGo() {
    keyboard.releaseAll();
    touch.drop();
    game.releaseTouch();
  }

  function listen() {
    const at = (event) => screen.toGame(event.clientX, event.clientY);
    addEventListener('pointerdown', (event) => {
      if (event.button === 0) touch.down(event.pointerId, ...at(event));
    });
    addEventListener('pointermove', (event) => {
      // The button was released where the page could not see it.
      if (event.pointerType === 'mouse' && !(event.buttons & 1)) touch.cancel(event.pointerId, ...at(event));
      else touch.move(event.pointerId, ...at(event));
    });
    addEventListener('pointerup', (event) => touch.up(event.pointerId, ...at(event)));
    addEventListener('pointercancel', (event) => touch.cancel(event.pointerId, ...at(event)));
    for (const type of ['contextmenu', 'dragstart', 'selectstart']) {
      addEventListener(type, (event) => event.preventDefault());
    }
    // iOS ignores some of the CSS that forbids scrolling and zooming.
    for (const type of ['touchmove', 'wheel', 'gesturestart']) {
      addEventListener(type, (event) => event.preventDefault(), { passive: false });
    }

    addEventListener('keydown', (event) => {
      if (ended) return;
      // Browser shortcuts stay the browser's. A Mac also sends no "keyup" for keys released while Command is held.
      if (event.ctrlKey || event.altKey || event.metaKey) {
        keyboard.releaseAll();
        return;
      }
      if (keyboard.press(event.code)) {
        event.preventDefault();
      } else if (event.code === 'Escape' || event.code === 'KeyR') {
        event.preventDefault();
        if (event.repeat) return;
        touch.drop();
        if (event.code === 'Escape') game.escape();
        else game.restart();
      }
    });
    addEventListener('keyup', (event) => keyboard.release(event.code));

    addEventListener('blur', letGo);
    document.addEventListener('visibilitychange', () => {
      if (ended) return;
      if (document.hidden) {
        letGo();
        ticks.pause();
        game.pageHidden();
      } else {
        game.pageShown();
      }
    });
  }
}

try {
  start();
  const { main } = await import('./game.js');
  main([]);
} catch (error) {
  fail('The game could not start.', error);
}
