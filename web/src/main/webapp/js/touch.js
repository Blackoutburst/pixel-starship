// One finger, or the mouse with its main button down, as the touches Android gave the game.

export const DOWN = 0;
export const UP = 1;
export const MOVE = 2;
export const CANCEL = 3;

export class Touch {
  #pointer = null;
  #waiting = [];

  down(pointer, x, y) {
    if (this.#pointer !== null) return; // a second finger
    this.#pointer = pointer;
    this.#waiting.push({ action: DOWN, x, y });
  }

  move(pointer, x, y) {
    if (pointer !== this.#pointer) return;
    const last = this.#waiting.at(-1);
    if (last?.action === MOVE) Object.assign(last, { x, y });
    else this.#waiting.push({ action: MOVE, x, y });
  }

  up(pointer, x, y) {
    this.#end(pointer, UP, x, y);
  }

  cancel(pointer, x, y) {
    this.#end(pointer, CANCEL, x, y);
  }

  #end(pointer, action, x, y) {
    if (pointer !== this.#pointer) return;
    this.#pointer = null;
    this.#waiting.push({ action, x, y });
  }

  // Lets go without clicking anything. The finger counts again once it is lifted and put down.
  drop() {
    this.#pointer = null;
    this.#waiting = [];
  }

  // The touches for the next tick. The game notes where the ship was grabbed in the frame after "down", so what comes
  // after a "down" waits one tick. Without this a quick drag would make the ship jump.
  read() {
    const down = this.#waiting.findIndex((touch) => touch.action === DOWN);
    return this.#waiting.splice(0, down < 0 ? this.#waiting.length : down + 1);
  }
}
