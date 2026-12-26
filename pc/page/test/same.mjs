// The trained bot in the page's game file makes the same choices as in Java, compared one by one, so a difference is found where it begins.

import { readFileSync } from 'node:fs';
import { open } from './helper.mjs';
import { nodeGame, PAGE } from './node-game.mjs';

export const JAVA_RUNS = JSON.parse(readFileSync(new URL('java-runs.json', import.meta.url), 'utf8'));

const { BotKeys, Run } = await import(`file://${PAGE}js/run.js`);

// The bot of bot.json for Node. `game` can be another object with the same functions, to listen in.
export async function theBot() {
  const read = (name) => JSON.parse(readFileSync(`${PAGE}${name}`, 'utf8'));
  const about = read('bot.json');
  const { default: create } = await import(`file://${PAGE}${about.module}`);
  return { ...about, create, settings: about.settings && read(about.settings) };
}

// Plays in Node. Gives the directions as one string and calls each(direction, hash of the input for every tenth choice), which may end the run with false.
export async function playInNode(seed, each = () => true) {
  const { game } = await nodeGame();
  const about = await theBot();
  let directions = '';
  let going = true;
  const listening = { botStart: game.botStart, botWeight: game.botWeight, botChoose: (pending) => {
    const hash = directions.length % 10 === 0 ? game.botInputHash(pending) : null;
    const direction = game.botChoose(pending);
    directions += direction;
    going = each(direction, hash) !== false;
    return direction;
  } };
  const run = new Run(game, seed, new BotKeys(game, { ...about, create: (settings) => about.create(settings, listening) }));
  while (!run.over && going) run.tick(false);
  return { directions, score: run.score, frames: run.frames };
}

// Plays in the page at this speed, to the end or until it has made so many choices, with the page's pictures loaded and every picture of the page made (only the graphics card's part is left out).
export async function playInPage(browser, url, seed, speed, most = Infinity) {
  const page = await open(browser, url, { clockwork: true, viewport: { width: 320, height: 480 }, files: { '**/bots/trained.js': { contentType: 'text/javascript',
    body: `import create from './trained.js?itself';
      export default (settings, game) => {
        window.directions = '';
        return create(settings, { botStart: game.botStart, botWeight: game.botWeight, botChoose: (pending) => {
          const direction = game.botChoose(pending);
          window.directions += direction;
          return direction;
        } });
      };` } } });
  await page.locator(`[data-speed="${speed}"]`).click();
  const end = await page.evaluate(async ([seed, most]) => {
    window.pcStarshipBot.begin({ seed });
    let pictures = 0;
    while (window.directions.length < most && !window.pcStarshipBot.state().over && !document.getElementById('cover-title').textContent.startsWith('The bot')) {
      window.runFrames(1); // 60 pictures a second, so at speed 1 every frame is drawn and at 64 every 64th at most
      if (++pictures % 50 === 0) await new Promise((done) => setTimeout(done));
    }
    const { frames, score } = window.pcStarshipBot.state();
    return { directions: window.directions, frames, score, pictures };
  }, [seed, most === Infinity ? 1e9 : most]);
  const { errors } = page;
  await page.context().close();
  return { ...end, errors };
}

// The first choice that differs, or the end if that does. Java's list is what was flown: it begins with "stay", and the last choice was never flown.
// `whole` false: the run here was stopped early.
export function difference(java, here, whole = true) {
  const flown = `4${here.directions}`.slice(0, -1);
  for (let n = 0; n < (whole ? Math.max(java.flown.length, flown.length) : flown.length); n++) {
    if (java.flown[n] !== flown[n]) return `flown from frame ${n * 6}: ${java.flown[n]} in Java, ${flown[n]} here`;
  }
  if (whole && (java.score !== here.score || java.frames !== here.frames)) return `${java.score} points in ${java.frames} frames in Java, ${here.score} in ${here.frames} here`;
  return null;
}
