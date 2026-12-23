// Which way the held keys point. Keys are read by their place on the keyboard (KeyboardEvent.code), so the same four
// keys are WASD on QWERTY and ZQSD on AZERTY.

const DIRECTIONS = {
  KeyW: 'up', ArrowUp: 'up',
  KeyA: 'left', ArrowLeft: 'left',
  KeyS: 'down', ArrowDown: 'down',
  KeyD: 'right', ArrowRight: 'right',
};
const SLOW = 'ShiftLeft';

export class Keyboard {
  #held = new Set();
  // Pressed since the last tick. A key tapped between two ticks still moves the ship once.
  #tapped = new Set();

  // True when the key steers the ship.
  press(code) {
    if (!(code in DIRECTIONS) && code !== SLOW) return false;
    if (!this.#held.has(code)) this.#tapped.add(code);
    this.#held.add(code);
    return true;
  }

  release(code) {
    this.#held.delete(code);
  }

  releaseAll() {
    this.#held.clear();
    this.#tapped.clear();
  }

  // Call once for each tick.
  read() {
    const down = new Set([...this.#held, ...this.#tapped]);
    const pointing = new Set([...down].map((code) => DIRECTIONS[code]));
    this.#tapped.clear();
    return {
      right: pointing.has('right') - pointing.has('left'),
      down: pointing.has('down') - pointing.has('up'),
      slow: down.has(SLOW),
    };
  }
}
