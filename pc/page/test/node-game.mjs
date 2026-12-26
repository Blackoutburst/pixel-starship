// The page's own game file in Node, without a picture: whole runs in seconds.

import { existsSync } from 'node:fs';
import { fileURLToPath } from 'node:url';

export const PAGE = fileURLToPath(new URL('../../../web/target/pixel-starship/pc-bot/', import.meta.url));

export async function nodeGame() {
  if (!existsSync(`${PAGE}js/game.wasm`)) throw new Error('Run build.sh first');
  const { load } = await import(`file://${PAGE}js/wasm-gc-module-runtime.min.js`);
  const drawn = { quads: 0, pictures: [], sounds: 0 };
  const { withoutTraces } = await import(`file://${PAGE}js/game.js`);
  globalThis.pcPage = {
    picture: (number, path) => { drawn.pictures[number] = path; },
    quad: () => { drawn.quads++; },
    letterWidth: () => 10,
    letterHeight: () => 46,
    sound: () => { drawn.sounds++; },
  };
  const { exports: game } = await load(`${PAGE}js/game.wasm`, { installImports: withoutTraces });
  return { game, drawn };
}

// As Long.toHexString writes it.
export const hash = (game) => ((BigInt(game.hashHigh() >>> 0) << 32n) | BigInt(game.hashLow() >>> 0)).toString(16);
