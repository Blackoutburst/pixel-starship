// The game's four small files (config, score, stat, ship), in the browser's local storage. When the browser forbids
// that, they last until the page is closed.

const PREFIX = 'pixel-starship/';
const memory = new Map();

export function readFile(name) {
  try {
    return localStorage.getItem(PREFIX + name) ?? memory.get(name) ?? null;
  } catch {
    return memory.get(name) ?? null;
  }
}

export function writeFile(name, content) {
  memory.set(name, content);
  try {
    localStorage.setItem(PREFIX + name, content);
  } catch (error) {
    console.warn('The game could not be saved:', error);
  }
}
