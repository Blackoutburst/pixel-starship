// The hand-written bot of tickets #10, #17 and #18 (untrained.net+rule): a network with weights set by hand, not trained, with a look-ahead and a rule. What it sees, counts and chooses is its own Java code
// (../../../rl), compiled into game.wasm; it watches every frame there. This file gives it its weights and keeps its rhythm. See ../../README.md.

import { DIRECTIONS, STAY } from '../../bot/js/directions.js';
import { KEYS } from '../js/run.js';

// Direction = column (left, stay, right) x 3 + row (up, stay, down).
const HELD = Array.from({ length: DIRECTIONS }, (_, d) => KEYS.FIRE
  | [KEYS.LEFT, 0, KEYS.RIGHT][Math.floor(d / 3)] | [KEYS.UP, 0, KEYS.DOWN][d % 3]);

export default function create({ input, frames, sizes, weights }, game) {
  const bytes = Uint8Array.from(atob(weights), (letter) => letter.charCodeAt(0));
  const numbers = new Float32Array(bytes.buffer);
  const wanted = game.botStart(input, sizes[0], sizes[1], frames);
  if (!wanted || wanted !== numbers.length || sizes[2] !== sizes[1] || sizes[3] !== DIRECTIONS) throw new Error('These weights do not fit the bot.');
  numbers.forEach((value, place) => game.botWeight(place, value));
  let next = STAY;
  return {
    // Asked every 6 frames (bot.json). What it chose the last time is held now, and what it chooses now the next time: so each choice starts to work 6 frames after it was made, and is held for 6 frames.
    choose() {
      const now = next;
      next = game.botChoose(now);
      return HELD[now];
    },
  };
}
