// The page where a bot plays the real game. Live: it decides here, 10 times a second, with its network (bot.json) and a
// rule. Recorded: the keys of its best run (best-run.json) are pressed again.
//
// The player's saved coins, upgrades and high score belong to the normal page. This one never touches the browser's
// storage: the game gets its files from the object `files` below, which is gone when the page is closed.

import { Music } from '../../js/music.js';
import { Screen } from '../../js/screen.js';
import { TICKS_PER_SECOND, Ticks } from '../../js/ticks.js';
import { clock, number, Panel } from './panel.js';
import { Policy } from './policy.js';
import { BotKeys, RecordedKeys, Run } from './run.js';

const GAME_WIDTH = 1920;
const GAME_HEIGHT = 1080;
// Pictures of the menus and the shop, and the ships and shields bought there; "h" is for Halloween. The bot never gets to
// see them, and without them the page starts in about half the time.
const NOT_NEEDED = new RegExp(`^h?(${[
  'ad[01]', 'back1?', 'bouncinglazer', 'buy[01]', 'coinmagnet', 'color', 'continue[01]', 'credits?1?', 'exit1?', 'header', 'high1?',
  'level', 'low1?', 'max', 'medium1?', 'o(n|ff)[01]', 'option1?', 'panel', 'piercinglazer', 'play1?', 'player[2-9](_1)?', 'powerup',
  'quality', 'restart1?', 'shieldup', 'shield_[2-6]', 'shop[01]', 'sound', 'upgrade[01]', 'use[01d]', 'visual[01]',
  '(bouncinglazer|coinmagnet|piercinglazer|shieldup)icon', 'power0',
].join('|')})$`);

const SPEEDS = [1, 4, 16, 64];
// Every upgrade of the shop at its highest level, and no looks bought; what the bot was trained with.
const EVERY_UPGRADE = `10 10 1 2 1 1${' false'.repeat(23)}`;
// The mean of 100 runs in training with every upgrade, seeds 1001 to 1100; the recording is the best of them.
const USUAL = 930000;
const RUNS = 100;
// A run is quiet at first: the ship is still slow and no enemy has come. The bot plays that part at once, until the ship
// flies at full speed and an enemy is on the screen, but not further than this, and not for longer: a slow device goes on
// at normal speed from where it is.
const FULL_FLIGHT = 4900;
const LONGEST_SKIP = 7200;
const LONGEST_SKIP_TIME = 10000; // milliseconds
// Meanwhile the game is shown racing by. A picture is drawn every so many milliseconds; where drawing takes long,
// only after this many times the longest wait between two frames, so that there is time left to play.
const SKIP_PICTURE_EVERY = 50;
const SKIP_PICTURE_SHARE = 1;
// A longer wait between two frames is not the drawing: the page was loading, or in the background.
const LONGEST_WAIT = 250;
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
  let skippingFor = 0; // milliseconds
  let overFor = 0; // seconds since the run ended
  let policy;
  let recording; // read when it is asked for, so that a visit starts sooner
  let broken = null; // what is wrong with the live bot's or the recording's file
  const best = { live: 0, recorded: 0 };
  const ticks = new Ticks();

  // The browser lets the music start with the first click or key, whatever it is on. A first click on "Sound on" must not
  // switch it off again, so the button looks at what could be heard before the click. Comes before Music listens too.
  let heard = false;
  for (const type of ['pointerdown', 'keydown']) {
    addEventListener(type, () => { heard = soundOn(); }, { capture: true, passive: true });
  }
  // Reading the music keeps a slow device busy for seconds, so that starts once the game can be seen.
  let music = new Music([]);
  function loadMusic() {
    if (musicAsked) return;
    musicAsked = true;
    music = new Music(['game']);
    updateMusic();
  }
  let musicAsked = false;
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
        await screen.load(pictures.split(' ').filter((name) => !NOT_NEEDED.test(name)));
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
          live, speed, paused, skipping, skippingFor, broken, score: run?.score, shield: run?.shield, held: run?.held,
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
    skippingFor = 0;
    overFor = 0;
    lastSkipPicture = -Infinity; // the first frame of a run is always drawn
    ticks.pause();
    broken = live ? policy.error : recording?.error;
    if (broken || (!live && !recording)) {
      music.pause('game');
      panel.source({ live, stat: EVERY_UPGRADE });
      panel.note('');
      if (broken) fail(live ? 'The bot cannot play live.' : 'The recording cannot be played.', broken);
      else loadRecording();
      return;
    }
    files.stat = live ? stat : recording.stat;
    files.score = `${live ? best.live : best.recorded} 0 0 0.0`;
    run = live ? new Run(game, seed, (g) => new BotKeys(g, policy.value))
      : new Run(game, recording.seed, (g) => new RecordedKeys(g, recording.choices));
    skipping = skip;
    panel.source({ live, stat: files.stat });
    panel.cover();
    note();
    updateMusic();
  }

  function choose(value) {
    live = value;
    if (recording?.error) recording = undefined; // try again
    begin();
  }

  let recordingAsked = false;
  async function loadRecording() {
    panel.cover('Loading the recording\u2026');
    if (recordingAsked) return;
    recordingAsked = true;
    recording = await fetchJson('best-run.json').catch((error) => ({ error }));
    recordingAsked = false;
    if (!live) begin();
  }

  function pause(value) {
    paused = value;
    if (paused) panel.cover('Paused', '', 'Continue');
    else panel.cover();
    ticks.pause();
    updateMusic();
  }

  function note(real = speed) {
    if (!skipping && real < speed * 0.8) {
      panel.note(`This device manages about ${Math.max(1, Math.round(real))}\u00d7 right now.`);
      return;
    }
    const what = live ? `Every run is new. Usually it gets about ${number(USUAL)} points, in ${clock(USUAL)}.`
      : `Its best of ${RUNS} runs: ${number(recording.score)} points in ${clock(recording.score)}.`;
    panel.note(skipped ? `${what} The first ${clock(skipped)} went by at high speed.` : what);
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
    if (!run.dying && score < LONGEST_SKIP && skippingFor < LONGEST_SKIP_TIME
      && (score < FULL_FLIGHT || !run.meetsEnemy)) return true;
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
  let lastSkipPicture = -Infinity;
  let slowest = 0; // the longest time between two frames since that picture
  function frame(time) {
    requestAnimationFrame(frame);
    const passed = Math.min(Math.max(time - lastFrame, 1000 / TICKS_PER_SECOND), LONGEST_WAIT);
    const milliseconds = passed * SHARE;
    lastFrame = time;
    if (!run || document.hidden) return;
    let drawn = true;
    if (!paused && !run.over) {
      const due = ticks.frame(time) * speed;
      if (skipping) {
        const first = lastSkipPicture === -Infinity;
        slowest = Math.max(slowest, passed);
        skippingFor += passed;
        const draw = time - lastSkipPicture > Math.max(SKIP_PICTURE_EVERY, slowest * SKIP_PICTURE_SHARE);
        if (draw) {
          lastSkipPicture = time;
          slowest = 0;
        }
        play(first ? 1 : Infinity, milliseconds, draw);
        drawn = draw || !skipping;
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
    if (run.score > 1) loadMusic();
    if (drawn) panel.run(run); // the numbers belong to the picture
    panel.state({ speed, paused, sound: soundOn(), skipping: skipping && !paused, over: run.over });
  }

  function end() {
    updateMusic();
    ticks.pause();
    if (live) return;
    const points = number(run.score);
    if (run.score === recording.score) panel.cover(`Run over at ${points}`, 'The end of the recorded run.', 'Watch again');
    else panel.cover('The recording went wrong', `It ended at ${points}, not ${number(recording.score)}.`, 'Try again');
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
    panel.cover(`Run over at ${number(run.score)}`,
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
      policy = await fetchJson('bot.json').then((file) => ({ value: new Policy(file) })).catch((error) => ({ error }));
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
