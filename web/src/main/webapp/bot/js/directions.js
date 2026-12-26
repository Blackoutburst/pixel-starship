// The nine directions the bot chooses from, and how often. A direction is a number from 0 to 8:
// (right + 1) * 3 + (down + 1), with right and down -1, 0 or 1.

// Frames between two choices, and also the delay before a choice works.
export const FRAMES = 6;
export const DIRECTIONS = 9;
export const STAY = 4;
export const right = (direction) => Math.floor(direction / 3) - 1;
export const down = (direction) => direction % 3 - 1;
