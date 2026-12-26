// Everything on the bot page that is not the game's own picture.

import { DIRECTIONS, STAY } from './directions.js';

const $ = (id) => document.getElementById(id);
// 20,570. By hand, because the first toLocaleString of a page takes a slow device a good part of a second.
export const number = (value) => String(value).replace(/\B(?=(\d{3})+$)/g, ',');

const UPGRADES = [ // in the order of the game's "stat" file, with the highest level in the shop
  ['Laser power', 'power0', 10],
  ['Shield', 'shieldupicon', 10],
  ['Shield pickups', 'shield0', 1],
  ['Bouncing laser', 'bouncinglazericon', 2],
  ['Piercing laser', 'piercinglazericon', 1],
  ['Coin magnet', 'coinmagneticon', 1],
];

export const levels = (stat) => stat.split(' ').slice(0, UPGRADES.length).map(Number);

export function clock(frames) {
  const seconds = Math.floor(frames / 60);
  const [hours, minutes] = [Math.floor(seconds / 3600), Math.floor(seconds / 60) % 60];
  const two = (value) => String(value).padStart(2, '0');
  return hours ? `${hours}:${two(minutes)}:${two(seconds % 60)}` : `${minutes}:${two(seconds % 60)}`;
}

export class Panel {
  #shown = {};
  #keys = [];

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
    // The nine directions are counted column by column; the grid is filled row by row.
    for (let i = 0; i < DIRECTIONS; i++) $('keys').append(document.createElement('i'));
    for (let d = 0; d < DIRECTIONS; d++) this.#keys.push($('keys').children[d % 3 * 3 + Math.floor(d / 3)]);
  }

  // Only what has changed is written: this is called for every picture.
  #once(name, value, write) {
    if (this.#shown[name] === value) return;
    this.#shown[name] = value;
    write(value);
  }

  run({ score, shield, held }) {
    this.#once('score', score, () => { $('score').textContent = number(score); });
    this.#once('time', clock(score), (time) => { $('time').textContent = time; });
    this.#once('shield', shield, () => {
      [...$('shield').children].forEach((pip, i) => pip.classList.toggle('on', i < shield));
      $('shield').setAttribute('aria-label', String(shield));
    });
    this.#once('held', held, () => this.#keys.forEach((key, d) => {
      key.classList.toggle('on', d === held && d !== STAY);
      key.classList.toggle('stay', d === held && d === STAY);
    }));
  }

  source({ live, stat }) {
    $('who').textContent = live ? 'A bot is playing, live' : 'A bot is playing, recorded';
    $('live').setAttribute('aria-pressed', live);
    $('recorded').setAttribute('aria-pressed', !live);
    const have = levels(stat);
    $('shield').replaceChildren(...Array.from({ length: have[1] }, () => document.createElement('i')));
    this.#shown = {};
    const list = UPGRADES.flatMap(([name, picture, most], i) => {
      // Laser power starts at 1, so that is not an upgrade yet.
      if (have[i] <= (i === 0 ? 1 : 0)) return [];
      const item = document.createElement('li');
      const image = document.createElement('img');
      image.src = `drawable/${picture}.png`;
      image.alt = '';
      item.append(image, most > 1 ? `${name} ${have[i]}/${most}` : name);
      return [item];
    });
    if (!list.length) {
      const item = document.createElement('li');
      item.textContent = 'No upgrades: a fresh save';
      list.push(item);
    }
    $('upgrades').replaceChildren(...list);
  }

  note(text) {
    this.#once('note', text, () => { $('note').textContent = text; });
  }

  state({ speed, paused, sound, skipping, over }) {
    this.#once('speed', speed, () => {
      for (const button of $('speeds').children) button.setAttribute('aria-pressed', Number(button.dataset.speed) === speed);
    });
    this.#once('paused', paused, () => { $('pause').textContent = paused ? 'Continue' : 'Pause'; });
    this.#once('over', over, () => { $('pause').disabled = over; });
    this.#once('sound', sound, () => { $('sound').textContent = sound ? 'Mute' : 'Sound on'; });
    this.#once('skipping', skipping, () => { $('skipping').hidden = !skipping; });
  }

  // Text over the picture; nothing when there is no title.
  cover(title = '', text = '', button = '') {
    this.#once('cover', `${title}|${text}|${button}`, () => {
      $('cover').hidden = !title;
      $('cover-title').textContent = title;
      $('cover-text').textContent = text;
      $('cover-button').hidden = !button;
      $('cover-button').textContent = button;
    });
  }
}
