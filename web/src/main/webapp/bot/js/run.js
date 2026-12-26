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

// The keys of a recording: one digit for each direction chosen, held for 6 frames. Where it was chosen several times in a
// row, that number follows in letters, a for 0 to j for 9: "4bc1" is direction 4 twelve times and then direction 1.
export class RecordedKeys {
  held = STAY;

  #game;
  #choices;
  #at = 0;
  #left = 0; // frames until the next part
  #frame = 0;
  #world = new World();

  constructor(game, choices) {
    this.#game = game;
    this.#choices = choices;
  }

  read() {
    if (this.#frame++ % FRAMES === 0) this.#game.look(this.#world);
    if (this.#left === 0) this.#next();
    this.#left--;
    return [right(this.held), down(this.held), 0];
  }

  #next() {
    let times = 0;
    this.held = this.#at < this.#choices.length ? Number(this.#choices[this.#at++]) : STAY;
    for (; this.#choices[this.#at] >= 'a'; this.#at++) times = times * 10 + this.#choices.charCodeAt(this.#at) - 97;
    this.#left = (times || 1) * FRAMES;
  }

  get meetsEnemy() {
    return this.#world.enemies > 0;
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
