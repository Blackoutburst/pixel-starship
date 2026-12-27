// The page where a bot plays Extra of Blackout's PC game. Live: the bot named in bot.json decides here. Recorded: the keys of its recorded run
// (best-run.json) are pressed again. Nothing is stored in the browser, and there is no way to play it yourself.

import { TICKS_PER_SECOND, Ticks } from '../../js/ticks.js';
import { loadGame } from './game.js';
import { clock, number, Panel } from './panel.js';
import { BotKeys, RecordedKeys, Run } from './run.js';
import { Screen } from './screen.js';
import { Sound } from './sound.js';

const SPEEDS = [1, 4, 16, 64];
const NEXT_RUN_AFTER = 10; // seconds
// The part of the time that playing may take. A device that needs more plays slower than was asked, but stays responsive.
const SHARE = 0.65;
const LONGEST_WAIT = 250; // milliseconds between two pictures; longer means that the page was in the background
// At higher speeds the effects would only be noise.
const FASTEST_WITH_EFFECTS = 4;

const page = (name) => new URL(`../${name}`, import.meta.url);
const stage = document.getElementById('stage');
let panel;

function fail(text, error) {
  console.error(error);
  if (panel) panel.cover(text, error?.message ?? '');
  else {
    document.getElementById('cover-title').textContent = text;
    document.getElementById('cover-text').textContent = error?.message ?? '';
  }
}

async function fetchJson(name) {
  const response = await fetch(page(name), { cache: 'no-cache' });
  if (!response.ok) throw new Error(`${name}: HTTP ${response.status}`);
  return response.json();
}

// Reads bot.json and what it names. Another bot takes the place of this one by changing files only, see README.md.
async function loadBot() {
  const about = await fetchJson('bot.json');
  const [{ default: create }, settings] = await Promise.all([import(page(about.module)), about.settings ? fetchJson(about.settings) : null]);
  return { ...about, create, settings };
}

async function start() {
  let run = null;
  let live = true;
  let speed = 1;
  let paused = false;
  let muted = false;
  let overFor = 0; // seconds since the run ended
  let recordingMatches = false; // the recorded run ended as recorded
  let bot = null;
  let botError = null;
  let recording = null; // read when it is asked for
  let recordingError = null;
  const best = { live: 0, recorded: 0 };
  const ticks = new Ticks();
  const sound = new Sound();
  const screen = new Screen(document.getElementById('screen'), () => [stage.clientWidth, stage.clientHeight]);

  // A first click on "Sound on" must not switch the sound off again, so the button looks at what could be heard before the click.
  let heard = false;
  for (const type of ['pointerdown', 'keydown']) {
    addEventListener(type, () => { heard = soundOn(); }, { capture: true, passive: true });
  }
  const still = () => paused || !run || run.over;
  const soundOn = () => !muted && (still() || sound.running);
  function updateSound() {
    sound.mute(muted || document.hidden);
    sound.music(!still() && !document.hidden);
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
      updateSound();
    },
  });

  const [game] = await Promise.all([
    loadGame(screen, (effect) => sound.effect(effect)),
    loadBot().then((value) => { bot = value; }).catch((error) => { botError = error; }),
  ]);

  // A new run. Every live run on the page gets its own seed; the tests give one, or a recording.
  function begin({ seed = crypto.getRandomValues(new Uint32Array(1))[0], keys = null } = {}) {
    run = null;
    paused = false;
    overFor = 0;
    ticks.pause();
    panel.source(live, bot?.name ?? 'A bot');
    const error = live ? botError : recordingError;
    if (error || (!live && !recording)) {
      if (error) stop(error);
      else {
        panel.note('');
        updateSound();
        loadRecording();
      }
      return;
    }
    const which = live ? 'live' : 'recorded';
    try {
      run = live ? new Run(game, seed, keys ? new RecordedKeys(keys) : new BotKeys(game, bot), best[which])
        : new Run(game, recording.seed, new RecordedKeys(recording.keys), best[which]);
    } catch (error) {
      stop(error);
      return;
    }
    panel.how(live ? bot.how : 'The keys the bot pressed in the recorded run, pressed again in the same game.');
    recordingMatches = false;
    panel.cover();
    note();
    updateSound();
    sound.effects(false);
    sound.rewind();
  }

  // Nothing plays any more, and the bot is not asked again until somebody starts a new run.
  function stop(error) {
    run = null;
    sound.effects(false);
    updateSound();
    panel.note('');
    fail(live ? 'The bot cannot play live.' : 'The recording cannot be played.', error);
  }

  function choose(value) {
    live = value;
    recordingError = null; // try again
    begin();
  }

  let asked = false;
  async function loadRecording() {
    panel.cover('Loading the recording\u2026');
    if (asked) return;
    asked = true;
    await fetchJson('best-run.json').then((value) => { recording = value; }).catch((error) => { recordingError = error; });
    asked = false;
    if (!live) begin();
  }

  function pause(value) {
    paused = value;
    if (paused) panel.cover('Paused', '', 'Continue');
    else panel.cover();
    ticks.pause();
    updateSound();
  }

  function note(real = speed) {
    if (real < speed * 0.8) panel.note(`This device manages about ${Math.max(1, Math.round(real))}\u00d7 right now.`);
    else if (!live) panel.note(`Its best of ${recording.runs} runs: ${number(recording.score)} points in ${clock(recording.frames)}.`);
    else panel.note(bot.usual ? `Every run is new. Usually it gets about ${number(bot.usual.score)} points, in ${clock(bot.usual.frames)}.` : 'Every run is new.');
  }

  // Plays this many frames, or as many as fit into the milliseconds, and draws the last one. A run always ends on a frame that is drawn.
  function play(count, milliseconds) {
    const until = performance.now() + milliseconds;
    let played = 1;
    for (; played < count && !run.over && performance.now() < until; played++) run.tick(false);
    screen.begin();
    run.tick(true);
    screen.redraw();
    return played;
  }

  // How fast it really goes, over about a second.
  const measured = { from: null, played: 0 };
  function measure(time, played) {
    if (measured.from === null || measured.speed !== speed || time - measured.from > 2000) Object.assign(measured, { from: time, played: 0, speed });
    measured.played += played;
    const seconds = (time - measured.from) / 1000;
    if (seconds < 1) return;
    note(measured.played / seconds / TICKS_PER_SECOND);
    Object.assign(measured, { from: time, played: 0 });
  }

  let lastFrame = 0;
  function frame(time) {
    requestAnimationFrame(frame);
    const passed = Math.min(Math.max(time - lastFrame, 1000 / TICKS_PER_SECOND), LONGEST_WAIT);
    lastFrame = time;
    if (!run || document.hidden) return;
    if (!paused) {
      try {
        advance(time, passed);
      } catch (error) {
        stop(error); // most likely the bot's
      }
    }
    if (!run) return;
    sound.load();
    panel.run(run, time);
    panel.state({ speed, paused, sound: soundOn(), over: run.over });
  }

  function advance(time, passed) {
    const due = ticks.frame(time);
    if (run.over) {
      // The original's picture goes on behind "Game Over".
      if (due) play(due, passed * SHARE);
      best[live ? 'live' : 'recorded'] = Math.max(best[live ? 'live' : 'recorded'], run.finalScore); // as the original: the final score
      if (live) count(passed / 1000);
      else if (recordingMatches) panel.cover(`Run over at ${scores()}`, 'The end of the recorded run.', 'Watch again', true);
    } else if (due) {
      measure(time, play(due * speed, passed * SHARE));
      const which = live ? 'live' : 'recorded';
      best[which] = Math.max(best[which], run.finalScore);
      if (run.over) end();
    }
    sound.effects(speed <= FASTEST_WITH_EFFECTS);
  }

  // The score at the death, and the game's own when shots in the air went on hitting; one number when they are the same.
  function scores() {
    return run.finalScore === run.score ? number(run.score) : `${number(run.score)} (${number(run.finalScore)} with the last shots)`;
  }

  function end() {
    updateSound();
    if (live) return;
    recordingMatches = run.score === recording.score && run.frames === recording.frames;
    if (recordingMatches) {
      panel.cover(`Run over at ${scores()}`, 'The end of the recorded run.', 'Watch again', true);
    } else {
      panel.cover('The recording went wrong', `It ended at ${number(run.score)}, not ${number(recording.score)}.`, 'Try again', true);
    }
  }

  function count(seconds) {
    overFor += seconds;
    if (overFor > NEXT_RUN_AFTER) {
      begin();
      return;
    }
    panel.cover(`Run over at ${scores()}`,
      `It played for ${clock(run.frames)}. Next run in ${Math.ceil(NEXT_RUN_AFTER - overFor)} s.`, 'New run now', true);
  }

  begin();
  new ResizeObserver(() => screen.fit()).observe(stage);
  addEventListener('resize', () => screen.fit());
  addEventListener('keydown', (event) => {
    if (event.ctrlKey || event.altKey || event.metaKey || event.repeat) return;
    if (event.code === 'Escape' && run && !run.over) pause(!paused);
    else if (event.code === 'KeyR') begin();
  });
  document.addEventListener('visibilitychange', () => {
    ticks.pause();
    updateSound();
  });
  requestAnimationFrame(frame);

  // For the tests.
  window.pcStarshipBot = {
    begin,
    game,
    screen,
    state: () => ({
      live, speed, paused, muted, quads: screen.quads, playing: sound.running, frames: run?.frames, score: run?.score, finalScore: run?.finalScore, best: best[live ? 'live' : 'recorded'], shield: run?.shield,
      power: run?.power, held: run?.held, over: run?.over, hash: `${game.hashHigh()} ${game.hashLow()}`,
    }),
  };
}

start().catch((error) => fail('The game could not start.', error));
