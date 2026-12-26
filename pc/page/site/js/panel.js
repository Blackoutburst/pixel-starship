// The footer. Its layout, look and buttons are the existing bot page's (bot/style.css, and its numbers and clock). What differs is what the PC game has:
// the time is not the score, up to 7 shields, and upgrades that come and go during the run.

import { DIRECTIONS, STAY } from '../../bot/js/directions.js';
import { clock, number } from '../../bot/js/panel.js';
import { KEYS } from './run.js';

export { clock, number };

const $ = (id) => document.getElementById(id);
const MOST_SHIELDS = 7;
const SHOTS = [1, 2, 3, 5, 7, 9, 9, 18]; // per salvo, by power: EntityPlayer.java:305-374
const CHANGED_FOR = 1500; // milliseconds an upgrade stays marked

// What the ship has now: [what it is, its picture in res/, the text].
export function upgrades(power, shield) {
  const shots = `${SHOTS[power]} ${SHOTS[power] === 1 ? 'shot' : 'shots'}`;
  const list = [power === 7 ? ['power', 'ultimatePower', `Ultimate power, ${shots}`]
    : power === 6 ? ['power', 'goldPower', `Gold power, ${shots}`] : ['power', 'power', `Laser power ${power}/5, ${shots}`]];
  if (power >= 6) list.push(['piercing', 'goldPower', 'Piercing laser']);
  if (power === 7) list.push(['bouncing', 'ultimatePower', 'Bouncing laser']);
  if (shield > 5) list.push(['shield', 'ultimateShield', `Ultimate shield ${shield}/7`]);
  else if (shield > 3) list.push(['shield', 'goldShield', `Gold shield ${shield}/5`]);
  else if (shield > 0) list.push(['shield', 'shieldItem', `Shield ${shield}/3`]);
  return list;
}

// The place in the 3x3 field of keys, as on the existing page: column by column.
export const direction = (keys) => {
  const axis = (less, more) => 1 + (keys & more ? 1 : 0) - (keys & less ? 1 : 0);
  return axis(KEYS.LEFT, KEYS.RIGHT) * 3 + axis(KEYS.UP, KEYS.DOWN);
};

export class Panel {
  #shown = {};
  #keys = [];
  #have = null; // power and shield at the last picture
  #marked = new Map(); // upgrade -> [better or worse, until when]

  constructor(speeds, actions) {
    for (const id of ['live', 'recorded', 'restart', 'pause', 'sound']) $(id).addEventListener('click', () => actions[id]());
    // The picture works like a video: a click pauses it and goes on again.
    $('screen').addEventListener('click', () => actions.pause());
    $('cover-button').addEventListener('click', () => actions.cover());
    $('cover').addEventListener('click', (event) => {
      if (event.target !== $('cover-button')) actions.pause();
    });
    for (const speed of speeds) {
      const button = document.createElement('button');
      button.textContent = `${speed}\u00d7`;
      button.dataset.speed = speed;
      button.setAttribute('aria-label', speed === 1 ? 'Normal speed' : `${speed} times as fast`);
      button.addEventListener('click', () => actions.speed(speed));
      $('speeds').append(button);
    }
    for (let i = 0; i < DIRECTIONS; i++) $('keys').append(document.createElement('i'));
    for (let d = 0; d < DIRECTIONS; d++) this.#keys.push($('keys').children[d % 3 * 3 + Math.floor(d / 3)]);
    $('shield').replaceChildren(...Array.from({ length: MOST_SHIELDS }, () => document.createElement('i')));
  }

  // Only what has changed is written: this is called for every picture.
  #once(name, value, write) {
    if (this.#shown[name] === value) return;
    this.#shown[name] = value;
    write(value);
  }

  run({ score, frames, shield, power, held }, now) {
    this.#once('score', score, () => { $('score').textContent = number(score); });
    this.#once('time', clock(frames), (time) => { $('time').textContent = time; });
    this.#once('shield', shield, () => {
      [...$('shield').children].forEach((pip, i) => pip.classList.toggle('on', i < shield));
      $('shield').setAttribute('aria-label', String(shield));
    });
    this.#once('held', direction(held), (at) => this.#keys.forEach((key, d) => {
      key.classList.toggle('on', d === at && d !== STAY);
      key.classList.toggle('stay', d === at && d === STAY);
    }));
    this.#upgrades(power, shield, now);
  }

  #upgrades(power, shield, now) {
    if (this.#have) {
      for (const [name, value] of [['power', power], ['shield', shield]]) {
        if (value !== this.#have[name]) this.#marked.set(name, [value > this.#have[name] ? 'found' : 'lost', now + CHANGED_FOR]);
      }
    }
    this.#have = { power, shield };
    for (const [name, [, until]] of this.#marked) if (now > until) this.#marked.delete(name);
    const mark = (name) => this.#marked.get(name)?.[0] ?? '';
    this.#once('upgrades', `${power} ${shield} ${mark('power')} ${mark('shield')}`, () => {
      const list = upgrades(power, shield).map(([name, picture, text]) => {
        const item = document.createElement('li');
        item.className = mark(name === 'shield' ? 'shield' : 'power');
        const image = document.createElement('span');
        image.className = 'picture';
        image.style.backgroundImage = `url(pc-bot/res/${picture}.png)`;
        item.append(image, text);
        return item;
      });
      if (!shield) {
        const item = document.createElement('li');
        item.className = mark('shield');
        item.textContent = 'No shield';
        list.push(item);
      }
      $('upgrades').replaceChildren(...list);
    });
  }

  source(live, name) {
    $('who').textContent = `${name} is playing Extra, ${live ? 'live' : 'recorded'}`;
    $('live').setAttribute('aria-pressed', live);
    $('recorded').setAttribute('aria-pressed', !live);
    this.#have = null;
    this.#marked.clear();
  }

  how(text) {
    $('how').textContent = text;
  }

  note(text) {
    this.#once('note', text, () => { $('note').textContent = text; });
  }

  state({ speed, paused, sound, over }) {
    this.#once('speed', speed, () => {
      for (const button of $('speeds').children) button.setAttribute('aria-pressed', Number(button.dataset.speed) === speed);
    });
    this.#once('paused', paused, () => { $('pause').textContent = paused ? 'Continue' : 'Pause'; });
    this.#once('over', over, () => { $('pause').disabled = over; });
    this.#once('sound', sound, () => { $('sound').textContent = sound ? 'Mute' : 'Sound on'; });
  }

  // Text over the picture; nothing when there is no title. `low` leaves the middle free for the game's own "Game Over".
  cover(title = '', text = '', button = '', low = false) {
    this.#once('cover', `${title}|${text}|${button}|${low}`, () => {
      $('cover').hidden = !title;
      $('cover').classList.toggle('low', low);
      $('cover-title').textContent = title;
      $('cover-text').textContent = text;
      $('cover-button').hidden = !button;
      $('cover-button').textContent = button;
    });
  }
}
