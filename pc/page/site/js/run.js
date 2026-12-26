// One run of the game, with a bot or a recording at the controls. The same for a page and for Node: nothing here draws or waits.

export const KEYS = { UP: 1, DOWN: 2, LEFT: 4, RIGHT: 8, SLOW: 16, FIRE: 32 };
export const FIELDS = 8;

// What a bot may know: what is on the screen, see ../../README.md.
export class View {
  things = new Float32Array(FIELDS * 1024);
  count = 0; // how many things there are

  read(game) {
    const numbers = game.look();
    if (numbers > this.things.length) this.things = new Float32Array(numbers * 2);
    for (let i = 0; i < numbers; i++) this.things[i] = game.thing(i);
    this.count = numbers / FIELDS;
    this.score = game.score();
    this.shield = game.shield();
    this.power = game.power();
    this.distance = game.distance();
    this.flight = game.flight();
    this.cross = game.cross();
    this.crossX = game.crossX();
    this.crossY = game.crossY();
    return this;
  }
}

// A bot decides every `every` frames; what it chose works `delay` frames after it looked.
export class BotKeys {
  #bot;
  #game;
  #view = new View();
  #frame = 0;
  #waiting = []; // [frame, keys]
  held = 0;

  constructor(game, { create, settings, every, delay }) {
    Object.assign(this, { every, delay });
    this.#game = game;
    this.#bot = create(settings, game);
  }

  next() {
    if (this.#frame % this.every === 0) this.#waiting.push([this.#frame + this.delay, this.#bot.choose(this.#view.read(this.#game)) & 63]);
    while (this.#waiting.length && this.#waiting[0][0] <= this.#frame) this.held = this.#waiting.shift()[1];
    this.#frame++;
    return this.held;
  }
}

// A recording: keys, for how many frames, keys, for how many frames, ...
export class RecordedKeys {
  #list;
  #at = 0;
  #left = 0;

  constructor(list) {
    this.#list = list;
  }

  next() {
    if (this.#left === 0) {
      if (this.#at >= this.#list.length) return 0;
      this.#left = this.#list[this.#at + 1];
      this.#at += 2;
    }
    this.#left--;
    return this.#list[this.#at - 2];
  }
}

export class Run {
  frames = 0;
  held = 0;
  over = false;
  score = 0; // at the death: what the recording is checked against
  finalScore = 0; // the game's own score, which still grows after the death while shots in the air hit (the corner of the picture)
  #game;
  #keys;

  constructor(game, seed, keys, highScore = 0) {
    this.#game = game;
    this.#keys = keys;
    game.start(seed | 0, highScore);
    this.#read();
  }

  // One frame. After the death the picture goes on, as in the original, but the run and its numbers do not.
  tick(draw) {
    if (this.over) {
      this.#game.frame(0, draw);
      this.finalScore = this.#game.score();
      return;
    }
    this.held = this.#keys.next();
    this.over = !this.#game.frame(this.held, draw);
    this.frames++;
    this.#read();
    if (this.over) this.held = 0;
  }

  #read() {
    this.score = this.finalScore = this.#game.score();
    this.shield = this.#game.shield();
    this.power = this.#game.power();
  }
}
