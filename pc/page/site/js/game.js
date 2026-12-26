// The game: Blackout's own Java files in game.wasm, and what they need from the page.

import { load } from './wasm-gc-module-runtime.min.js';

const url = (name) => new URL(name, import.meta.url).href;

// `screen` gets the pictures, `sound` the numbers of the sound effects.
export async function loadGame(screen, sound) {
  const font = await fetch(url('../res/font.json')).then((response) => response.json());
  const names = [];
  globalThis.pcPage = {
    picture: (number, path) => { names[number] = path; },
    quad: screen.quad.bind(screen),
    letterWidth: (letter) => font.widths[letter] ?? font.widths[63],
    letterHeight: () => font.height,
    sound,
  };
  const { exports: game } = await load(url('game.wasm'), { installImports: withoutTraces });
  game.start(1, 0); // makes it ask for its pictures
  const otherLight = game.light() === 2 ? 'light' : 'light2';
  await screen.load(names.map((path) => {
    const name = path.replace('res/', '');
    return NOT_NEEDED.has(name) || name === otherLight ? null : url(`../res/${name}.png`);
  }));
  return game;
}

// The legacy code takes finished shots out of its lists while going through them and catches the exception, many times a second
// (ProjectilesManager.java:35-42). TeaVM writes down where each one came from, which took most of the time of a frame. Nobody reads that here.
export function withoutTraces(imports) {
  imports.teavm.takeStackTrace = () => ({ getStack: () => [] });
}

// Pictures of the menu and the computer player. The page does not have them.
const NOT_NEEDED = new Set(['texture', 'ia', 'soundIcons', 'language']);
