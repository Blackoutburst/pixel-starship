// One run of the game with the bot, or a recording, at the controls.

import { down, FRAMES, right, STAY } from './directions.js';
import { Rhythm } from './rhythm.js';
import { World } from './world.js';

// The explosion, up to just before the game would show its own buttons and save the score.
const EXPLOSION = 48;

// java.util.Random takes its seeds from Math.random. With the same start the same run comes out, here and in training.
function startChance(seed) {
  let state = seed;
  Math.random = () => {
    state = (state * 1664525 + 1013904223) % 4294967296;
    return state / 4294967296;
  };
}

// The bot looks 10 times a second. What it chooses works from the next look on, 6 frames later, as in training.
export class BotKeys {
  held = STAY;

  #game;
  #policy;
  #world = new World();
  #rhythm = new Rhythm(); // what it remembers of the looks before, for this run only
  #next = STAY;
  #frame = 0;

  constructor(game, policy) {
    this.#game = game;
    this.#policy = policy;
  }

  // The keys for the next frame: right, down, half speed.
  read() {
    if (this.#frame++ % FRAMES === 0) {
      this.held = this.#next;
      this.#game.look(this.#world);
      this.#world.score = this.#game.score();
      this.#rhythm.see(this.#world);
      this.#next = this.#policy.choose(this.#world, this.held);
    }
    return [right(this.held), down(this.held), 0];
  }

  // An enemy ship is on the screen.
  get meetsEnemy() {
    return this.#world.enemies > 0;
  }
}

// The keys of a recording: a list of right, down, half speed, number of frames.
export class RecordedKeys {
  held = STAY;

  #keys;
  #part = 0;
  #used = 0;

  constructor(keys) {
    this.#keys = keys;
  }

  read() {
    if (this.#part < this.#keys.length && this.#used === this.#keys[this.#part][3]) {
      this.#part++;
      this.#used = 0;
    }
    if (this.#part >= this.#keys.length) return [0, 0, 0];
    this.#used++;
    const [toRight, toDown, slow] = this.#keys[this.#part];
    this.held = (toRight + 1) * 3 + toDown + 1;
    return [toRight, toDown, slow];
  }

  get meetsEnemy() {
    return false;
  }
}

export class Run {
  #game;
  #keys;
  #explosion = 0;

  constructor(game, seed, makeKeys) {
    this.#game = game;
    startChance(seed);
    game.reset();
    this.#keys = makeKeys(game);
  }

  tick(draw) {
    if (this.over) return;
    if (this.dying) {
      this.#explosion++;
      this.#game.tick(0, 0, false, draw);
    } else {
      const [toRight, toDown, slow] = this.#keys.read();
      this.#game.tick(toRight, toDown, slow === 1, draw);
    }
  }

  get score() {
    return this.#game.score();
  }

  get shield() {
    return this.#game.shield();
  }

  get dying() {
    return this.#game.dying();
  }

  get over() {
    return this.#explosion >= EXPLOSION;
  }

  get held() {
    return this.dying ? STAY : this.#keys.held;
  }

  get meetsEnemy() {
    return this.#keys.meetsEnemy;
  }
}
