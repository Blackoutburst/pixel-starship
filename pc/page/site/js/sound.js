// The PC game's music and sound effects. Browsers allow no sound before the first click, tap or key.

import { MUSIC } from './music.js';

// The places are the numbers in java/Game/PlaySound.java. The two of the menu are never heard here.
const SOUNDS = ['backShip', 'death', 'explosion', 'goldShield', 'hit', 'item', 'itemX', null, null, 'powerDown', 'powerGold', 'powerUp', 'shield',
  'shoot', 'ultimatePower', 'ultimateShield'];
// legacy/Game/Update.java:33-35: past the second place the music jumps back to the first. Samples, at 44100 per second.
const [AGAIN_FROM, AGAIN_AT] = [316000 / 44100, 7767000 / 44100];
const GESTURES = ['pointerdown', 'pointerup', 'touchend', 'mousedown', 'click', 'keydown'];
const file = (name) => new URL(`../song/${name}.mp3`, import.meta.url);

export class Sound {
  #context;
  #loud; // everything goes through this, so that muting is immediate
  #buffers = new Map();
  #playing = new Map(); // one of each effect at a time: a new one cuts off the last, as the original's Clip does
  #due = new Set();
  #music = null;
  #musicFrom = 0;
  #position = 0;
  #wanted = false;
  #asked = false;

  constructor() {
    const Context = window.AudioContext ?? window.webkitAudioContext;
    if (!Context) return;
    this.#context = new Context();
    this.#loud = this.#context.createGain();
    this.#loud.connect(this.#context.destination);
    for (const type of GESTURES) addEventListener(type, () => {
      if (this.#context.state !== 'running') this.#context.resume().catch(() => {});
    }, { capture: true, passive: true });
  }

  // Once the game can be seen: reading the music keeps a slow device busy.
  load() {
    if (this.#asked || !this.#context) return;
    this.#asked = true;
    for (const name of [MUSIC, ...SOUNDS]) if (name) this.#load(name);
  }

  async #load(name) {
    try {
      const response = await fetch(file(name));
      if (!response.ok) throw new Error(`HTTP ${response.status}`);
      const data = await response.arrayBuffer();
      this.#buffers.set(name, await new Promise((done, failed) => this.#context.decodeAudioData(data, done, failed)));
      if (name === MUSIC && this.#wanted) this.#start();
    } catch (error) {
      console.warn(`No sound ${name}:`, error);
    }
  }

  // The game says which effect starts in this frame.
  effect(number) {
    this.#due.add(SOUNDS[number]);
  }

  // Plays the effects of the frames since the last picture, each once; or forgets them.
  effects(play) {
    if (play && this.#context?.state === 'running') {
      for (const name of this.#due) {
        const buffer = this.#buffers.get(name);
        if (!buffer) continue;
        this.#playing.get(name)?.stop();
        const source = this.#context.createBufferSource();
        source.buffer = buffer;
        source.connect(this.#loud);
        source.start();
        this.#playing.set(name, source);
      }
    }
    this.#due.clear();
  }

  // The music from its beginning, for a new run.
  rewind() {
    this.#stop();
    this.#position = 0;
    if (this.#wanted) this.#start();
  }

  music(on) {
    if (on === this.#wanted) return;
    this.#wanted = on;
    if (on) this.#start();
    else this.#stop();
  }

  #start() {
    const buffer = this.#buffers.get(MUSIC);
    if (this.#music || !buffer) return;
    this.#music = this.#context.createBufferSource();
    Object.assign(this.#music, { buffer, loop: true, loopStart: AGAIN_FROM, loopEnd: AGAIN_AT });
    this.#music.connect(this.#loud);
    this.#music.start(0, this.#position);
    this.#musicFrom = this.#context.currentTime;
  }

  #stop() {
    if (!this.#music) return;
    let at = this.#position + this.#context.currentTime - this.#musicFrom;
    while (at > AGAIN_AT) at -= AGAIN_AT - AGAIN_FROM;
    this.#position = at;
    this.#music.stop();
    this.#music = null;
  }

  mute(value) {
    if (this.#loud) this.#loud.gain.value = value ? 0 : 1;
  }

  // Whether the music can be heard now, but for the mute button. On a page without music: whether the effects can.
  get running() {
    return this.#context?.state === 'running' && (MUSIC ? this.#music !== null : this.#wanted);
  }
}
