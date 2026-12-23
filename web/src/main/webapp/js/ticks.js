// The original counts frames and was made for a 60 Hz screen. This turns the browser's animation frames, at any rate,
// into 60 game ticks per second.

export const TICKS_PER_SECOND = 60;

const STEP = 1000 / TICKS_PER_SECOND;
// After a longer gap (a sleeping computer, a stuck tab) the game goes on where it was instead of racing to catch up.
const LONGEST_GAP = 250;
// A frame this close to 1/60 s comes from a 60 Hz screen: browsers round the time to as much as 1 ms.
const SAME_AS_STEP = 1.2;

export class Ticks {
  #last = null;
  #owed = 0;

  // How many ticks to run for the animation frame at this time (milliseconds).
  frame(time) {
    if (this.#last === null) {
      this.#last = time;
      return 1;
    }
    const passed = Math.min(Math.max(time - this.#last, 0), LONGEST_GAP);
    this.#last = time;
    this.#owed += passed;

    let ticks = Math.floor(this.#owed / STEP);
    if (Math.abs(passed - STEP) < SAME_AS_STEP) {
      // On a 60 Hz screen show every tick once. Only when a whole tick of difference has built up is one dropped or
      // added, so the speed stays right without the picture stuttering.
      ticks = this.#owed < 0 ? 0 : this.#owed > 2 * STEP ? 2 : 1;
    }
    this.#owed -= ticks * STEP;
    return ticks;
  }

  // Forget the time that has passed since the last frame.
  pause() {
    this.#last = null;
  }
}
