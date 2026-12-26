// How the bot chooses: a trained network and a rule. The network: 233 numbers in, two layers of 128 with tanh, one number
// out for each of the nine directions. The rule, written by hand: only the directions that cost the fewest shields
// (damage.js) are allowed; of these the one with the largest number wins. The weights are in bot.json, as the training
// exports them.

import { DIRECTIONS } from './directions.js';
import { Features, INPUT_SIZE } from './features.js';
import { World } from './world.js';

const FORMAT = 'pixelstarship-policy-2';
// How the training counts hits; 4 is with the shots that the enemies on the screen are about to fire.
const COUNT = 4;
const f = Math.fround;

// The training uses this instead of the exact tanh.
function tanh(x) {
  if (x > f(4.97)) return 1;
  if (x < f(-4.97)) return -1;
  const s = f(x * x);
  const above = f(135135 + f(s * f(17325 + f(s * f(378 + s)))));
  const below = f(135135 + f(s * f(62370 + f(s * f(3150 + f(s * 28))))));
  return f(f(x * above) / below);
}

export class Policy {
  // The nine numbers of the last choice, before the rule.
  output = new Float32Array(DIRECTIONS);

  #layers;
  #rule;
  #features = new Features();

  // Throws an error that says what is wrong when the file does not fit this page.
  constructor(file) {
    const wrong = (what) => new Error(`The bot's file (bot.json) does not fit this page: ${what}.`);
    if (file?.format !== FORMAT) throw wrong(`its format is "${file?.format}", not "${FORMAT}"`);
    if (file.input !== INPUT_SIZE) throw wrong(`it wants ${file.input} numbers as input, this page gives ${INPUT_SIZE}`);
    if (file.count !== COUNT) throw wrong(`it was trained with another count of the hits (${file.count}, not ${COUNT})`);
    if (file.rule?.penalty !== 'strict') throw wrong('its rule is not "strict"');
    this.#rule = file.rule;
    let size = INPUT_SIZE;
    if (!Array.isArray(file.layers) || !file.layers.length) throw wrong('it has no layers');
    this.#layers = file.layers.map(({ from, to, weights, bias }) => {
      if (from !== size || weights?.length !== from * to || bias?.length !== to) throw wrong('its layers have the wrong size');
      size = to;
      return { from, to, weights: Float32Array.from(weights), bias: Float32Array.from(bias), result: new Float32Array(to) };
    });
    if (size !== DIRECTIONS) throw wrong(`it chooses between ${size} directions, not ${DIRECTIONS}`);
    // The size of the input can stay the same while its meaning changes. The file brings a few screens with what the
    // training program made of them; this page has to make the same of them.
    if (!file.examples?.length) throw wrong('it has no examples to check the input with');
    file.examples.forEach((example, i) => {
      const input = this.#features.read(worldOf(example.screen), example.pending);
      if (example.input.some((value, n) => !(Math.abs(value - input[n]) < 1e-4))) {
        throw wrong(`it was trained with another version of the input (example ${i + 1})`);
      }
      if (this.decide(input) !== example.direction) throw wrong(`it chooses differently here than in training (example ${i + 1})`);
    });
  }

  // The direction for this screen, while the keys of direction `held` are down for 6 more frames.
  choose(world, held) {
    return this.decide(this.#features.read(world, held));
  }

  decide(input) {
    let values = input;
    this.#layers.forEach(({ from, to, weights, bias, result }, n) => {
      result.set(bias);
      for (let i = 0; i < from; i++) {
        const value = values[i];
        if (value === 0) continue;
        for (let j = 0, at = i * to; j < to; j++, at++) result[j] += f(value * weights[at]);
      }
      if (n < this.#layers.length - 1) for (let j = 0; j < to; j++) result[j] = tanh(result[j]);
      values = result;
    });
    this.output.set(values);
    let best = -1;
    for (let i = 0; i < DIRECTIONS; i++) {
      const dearer = input[this.#rule.first + i * this.#rule.every] > 0;
      if (!dearer && (best < 0 || values[i] > values[best])) best = i;
    }
    return best;
  }
}

// A screen as bot.json writes it.
export function worldOf(screen) {
  const world = new World();
  world.ship(screen.shipX, screen.shipY, screen.shield, screen.speed);
  world.score = screen.score ?? 0;
  for (const hazard of screen.hazards) world.hazard(...hazard);
  screen.enemies.forEach(([x, y, type, next, beam, turn], i) => {
    world.enemy(x, y, type);
    world.enemyNext[i] = next;
    world.enemyBeam[i] = beam;
    world.enemyTurn[i] = turn;
  });
  if (screen.pickup) world.item = { x: Math.fround(screen.pickup[0]), y: Math.fround(screen.pickup[1]) };
  return world;
}
