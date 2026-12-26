// The page where a bot plays the real game. Live: its network (bot.json) decides here, 10 times a second. Recorded: the
// keys of its best run without upgrades (best-run.json) are pressed again.
//
// The player's saved coins, upgrades and high score belong to the normal page. This one never touches the browser's
// storage: the game gets its files from the object `files` below, which is gone when the page is closed.

import { Music } from '../../js/music.js';
import { Screen } from '../../js/screen.js';
import { TICKS_PER_SECOND, Ticks } from '../../js/ticks.js';
import { clock, Panel } from './panel.js';
import { Policy } from './policy.js';
import { BotKeys, RecordedKeys, Run } from './run.js';

const GAME_WIDTH = 1920;
const GAME_HEIGHT = 1080;
const REMOVED_PICTURES = ['ad0', 'ad1', 'had0', 'had1'];

const SPEEDS = [1, 4, 16, 64];
// Every upgrade of the shop at its highest level, and no looks bought; what the bot was trained with.
const EVERY_UPGRADE = `10 10 1 2 1 1${' false'.repeat(23)}`;
const FRESH = `1 0 0 0 0 0${' false'.repeat(23)}`;
// A run is quiet at first: the ship is still slow and no enemy has come. The bot plays that part at once, until the ship
// flies at full speed and an enemy is on the screen, but not further than this.
const FULL_FLIGHT = 4900;
const LONGEST_SKIP = 7200;
// Meanwhile a picture is only drawn every so many milliseconds, and less often where drawing takes long.
const SKIP_PICTURE_EVERY = 120;
const SKIP_PICTURE_SHARE = 6;
// The part of the time that playing may take. A device that needs more plays slower than was asked, but stays responsive.
const SHARE = 0.65;
const NEXT_RUN_AFTER = 10; // seconds

const stage = document.getElementById('stage');
const files = { config: '2 false', score: '0 0 0 0.0', stat: EVERY_UPGRADE, ship: '0 0 0 0' };

let panel;

function fail(text, error) {
  console.error(error);
  panel.cover(text, error?.message ?? '');
}

async function fetchJson(name) {
  const response = await fetch(new URL(`../${name}`, import.meta.url));
  if (!response.ok) throw new Error(`${name}: HTTP ${response.status}`);
  return response.json();
}

function start() {
  let game;
  let run = null;
  let live = true;
  let speed = 1;
  let paused = false;
  let muted = false;
  let skipping = false;
  let skipped = 0;
  let overFor = 0; // seconds since the run ended
  let policy;
  let recording;
  let broken = null; // what is wrong with the live bot's or the recording's file
  const best = { live: 0, recorded: 0 };
  const ticks = new Ticks();

  // The browser lets the music start with the first click or key, whatever it is on. A first click on "Sound on" must not
  // switch it off again, so the button looks at what could be heard before the click. Comes before Music listens too.
  let heard = false;
  for (const type of ['pointerdown', 'keydown']) {
    addEventListener(type, () => { heard = soundOn(); }, { capture: true, passive: true });
  }
  const music = new Music(['game']);
  const wanted = new Set();
  const still = () => paused || !run || run.over;
  // While the game stands still there is nothing to hear, but the button keeps saying what comes after.
  const soundOn = () => (still() ? !muted : music.audible().length > 0);
  function updateMusic() {
    const silent = muted || document.hidden || still();
    for (const name of wanted) if (silent) music.pause(name); else music.play(name);
  }

  // The last picture, to draw it again when the window changes while the game stands still.
  let picture = [];
  const screen = new Screen(document.getElementById('screen'), GAME_WIDTH, GAME_HEIGHT,
    () => [stage.clientWidth, stage.clientHeight]);
  function redraw() {
    for (const [name, ...values] of picture) screen[name](...values);
  }

  panel = new Panel(SPEEDS, {
    live: () => choose(true),
    recorded: () => choose(false),
    restart: () => begin(),
    cover: () => (paused ? pause(false) : begin()),
    pause: () => {
      if (run && !run.over) pause(!paused);
    },
    speed: (value) => { speed = value; },
    sound: () => {
      muted = heard;
      updateMusic();
    },
  });

  window.pixelStarshipPlatform = {
    async run(compiledGame, pictures) {
      try {
        await screen.load(pictures.split(' ').filter((name) => !REMOVED_PICTURES.includes(name)));
        game = compiledGame;
        game.start();
        begin();
        listen();
        requestAnimationFrame(frame);
      } catch (error) {
        fail('The game could not be loaded.', error);
        return;
      }
      window.pixelStarshipBot = {
        begin,
        state: () => ({
          live, speed, paused, skipping, broken, score: run?.score, shield: run?.shield, held: run?.held,
          dying: run?.dying, over: run?.over, files: { ...files }, audible: music.audible(),
        }),
      };
    },
    exit() {},
    now: () => performance.now(),
    readFile: (name) => files[name] ?? null,
    writeFile: (name, content) => { files[name] = content; },
    picture: (name, part) => screen.picture(name)[part],
    clear: (...color) => {
      picture = [['clear', ...color]];
      screen.clear(...color);
    },
    drawQuads: (source, destination, corners, quads) => {
      picture.push(['drawQuads', source, destination, corners.slice(0, quads * 32), quads]);
      screen.drawQuads(source, destination, corners, quads);
    },
    playTrack: (name) => {
      wanted.add(name);
    },
    pauseTrack: (name) => {
      wanted.delete(name);
      music.pause(name);
    },
    seekTrack: (name, seconds) => music.seek(name, seconds),
  };

  // A new run. The tests give it a seed and a save; on the page every live run gets its own seed.
  function begin({ seed = crypto.getRandomValues(new Uint32Array(1))[0], stat = EVERY_UPGRADE, skip = true } = {}) {
    run = null;
    paused = false;
    skipping = false;
    skipped = 0;
    overFor = 0;
    ticks.pause();
    broken = live ? policy.error : recording.error;
    if (broken) {
      music.pause('game');
      panel.source({ live, stat: live ? stat : FRESH });
      panel.note('');
      fail(live ? 'The bot cannot play live.' : 'The recording cannot be played.', broken);
      return;
    }
    files.stat = live ? stat : recording.stat;
    files.score = `${live ? best.live : best.recorded} 0 0 0.0`;
    run = live ? new Run(game, seed, (g) => new BotKeys(g, policy.value))
      : new Run(game, recording.seed, () => new RecordedKeys(recording.keys));
    skipping = live && skip;
    panel.source({ live, stat: files.stat });
    panel.cover();
    note();
    updateMusic();
  }

  function choose(value) {
    live = value;
    begin();
  }

  function pause(value) {
    paused = value;
    if (paused) panel.cover('Paused', '', 'Continue');
    else panel.cover();
    ticks.pause();
    updateMusic();
  }

  function note(real = speed) {
    if (!live) {
      panel.note(`Its best of 100 runs without upgrades: ${recording.score.toLocaleString('en-US')} points in ${clock(recording.score)}.`);
    } else if (!skipping && real < speed * 0.8) {
      panel.note(`This device manages about ${Math.max(1, Math.round(real))}\u00d7 right now.`);
    } else {
      panel.note(skipped ? `Every run is new. The first ${clock(skipped)} went by at high speed.` : 'Every run is new.');
    }
  }

  // Plays this many ticks, or as many as fit into the milliseconds, and draws the last one.
  function play(count, milliseconds, draw = true) {
    const until = performance.now() + milliseconds;
    let played = 0;
    while (played < count - 1 && !run.over && performance.now() < until) {
      run.tick(false);
      played++;
      if (skipping && !stillQuiet()) break;
    }
    run.tick(draw || !skipping);
    return played + 1;
  }

  function stillQuiet() {
    const { score } = run;
    if (!run.dying && score < LONGEST_SKIP && (score < FULL_FLIGHT || !run.meetsEnemy)) return true;
    skipping = false;
    skipped = score;
    ticks.pause();
    note();
    return false;
  }

  // How fast it really goes, over about a second.
  const measured = { from: null, played: 0 };
  function measure(time, played) {
    if (measured.from === null || time - measured.from > 2000) Object.assign(measured, { from: time, played: 0 });
    measured.played += played;
    const seconds = (time - measured.from) / 1000;
    if (seconds < 1) return;
    note(measured.played / seconds / TICKS_PER_SECOND);
    Object.assign(measured, { from: time, played: 0 });
  }

  let lastFrame = 0;
  let lastSkipPicture = 0;
  let slowest = 0; // the longest time between two frames since that picture
  function frame(time) {
    requestAnimationFrame(frame);
    const passed = time - lastFrame;
    const milliseconds = Math.min(Math.max(passed, 1000 / TICKS_PER_SECOND), 250) * SHARE;
    lastFrame = time;
    if (!run || document.hidden) return;
    if (!paused && !run.over) {
      const due = ticks.frame(time) * speed;
      if (skipping) {
        slowest = Math.max(slowest, passed);
        const draw = time - lastSkipPicture > Math.max(SKIP_PICTURE_EVERY, slowest * SKIP_PICTURE_SHARE);
        if (draw) {
          lastSkipPicture = time;
          slowest = 0;
        }
        play(Infinity, milliseconds, draw);
        measured.from = null;
      } else if (due > 0) {
        measure(time, play(due, milliseconds));
      }
      const which = live ? 'live' : 'recorded';
      best[which] = Math.max(best[which], run.score);
      if (run.over) end();
    } else if (run.over && live) {
      count(time);
    }
    panel.run(run);
    panel.state({ speed, paused, sound: soundOn(), skipping, over: run.over });
  }

  function end() {
    updateMusic();
    ticks.pause();
    if (live) return;
    const points = run.score.toLocaleString('en-US');
    if (run.score === recording.score) panel.cover(`Run over at ${points}`, 'The end of the recorded run.', 'Watch again');
    else panel.cover('The recording went wrong', `It ended at ${points}, not ${recording.score.toLocaleString('en-US')}.`, 'Try again');
  }

  let lastTime = null;
  function count(time) {
    if (overFor === 0) lastTime = time;
    overFor += Math.min(Math.max(time - lastTime, 0), 250) / 1000 + 1e-6;
    lastTime = time;
    if (overFor > NEXT_RUN_AFTER) {
      begin();
      return;
    }
    panel.cover(`Run over at ${run.score.toLocaleString('en-US')}`,
      `It played for ${clock(run.score)}. Next run in ${Math.ceil(NEXT_RUN_AFTER - overFor)} s.`, 'New run now');
  }

  function listen() {
    new ResizeObserver(() => {
      screen.fit();
      redraw();
    }).observe(stage);
    document.getElementById('screen').addEventListener('webglcontextrestored', redraw);
    addEventListener('keydown', (event) => {
      if (event.ctrlKey || event.altKey || event.metaKey || event.repeat) return;
      if (event.code === 'Escape' && run && !run.over) pause(!paused);
      else if (event.code === 'KeyR') begin();
    });
    document.addEventListener('visibilitychange', () => {
      ticks.pause();
      updateMusic();
    });
  }

  return {
    async load() {
      const [bot, best] = await Promise.allSettled([fetchJson('bot.json').then((file) => new Policy(file)), fetchJson('best-run.json')]);
      policy = { value: bot.value, error: bot.reason };
      recording = best.value ?? { error: best.reason };
    },
  };
}

try {
  const page = start();
  const [, { main }] = await Promise.all([page.load(), import('./game.js')]);
  main([]);
} catch (error) {
  if (panel) fail('The game could not start.', error);
  else {
    console.error(error);
    document.getElementById('cover-title').textContent = 'The game could not start.';
    document.getElementById('cover-text').textContent = error.message;
  }
}
