// The two looping tracks. Browsers allow no sound before the first click, tap or key press. The game does not need to
// know: a track that should be playing simply starts then.

const GESTURES = ['pointerdown', 'pointerup', 'touchend', 'mousedown', 'click', 'keydown'];

export class Music {
  #context = null;
  #tracks = new Map();

  constructor(names) {
    const Context = window.AudioContext ?? window.webkitAudioContext;
    if (!Context) return;
    this.#context = new Context();
    for (const type of GESTURES) addEventListener(type, () => this.#wake(), { capture: true, passive: true });
    for (const name of names) this.#load(name);
  }

  #wake() {
    // Also needed later: iOS stops the sound after a phone call.
    if (this.#context.state !== 'running') this.#context.resume().catch(() => {});
  }

  async #load(name) {
    const track = { buffer: null, wanted: false, position: 0, source: null, startedAt: 0 };
    this.#tracks.set(name, track);
    try {
      const response = await fetch(`audio/${name}.mp3`);
      if (!response.ok) throw new Error(`HTTP ${response.status}`);
      const data = await response.arrayBuffer();
      // Older Safari only knows the callback form.
      track.buffer = await new Promise((done, failed) => this.#context.decodeAudioData(data, done, failed));
      if (track.wanted) this.#start(track);
    } catch (error) {
      console.warn(`No ${name} music:`, error);
    }
  }

  #start(track) {
    if (track.source || !track.buffer) return;
    track.source = this.#context.createBufferSource();
    track.source.buffer = track.buffer;
    track.source.loop = true;
    track.source.connect(this.#context.destination);
    track.source.start(0, track.position);
    track.startedAt = this.#context.currentTime - track.position;
  }

  play(name) {
    const track = this.#tracks.get(name);
    if (!track) return;
    track.wanted = true;
    this.#start(track);
  }

  pause(name) {
    const track = this.#tracks.get(name);
    if (!track) return;
    track.wanted = false;
    if (!track.source) return;
    track.position = (this.#context.currentTime - track.startedAt) % track.buffer.duration;
    track.source.stop();
    track.source.disconnect();
    track.source = null;
  }

  seek(name, seconds) {
    const track = this.#tracks.get(name);
    if (!track) return;
    const playing = track.source !== null;
    if (playing) this.pause(name);
    track.position = seconds;
    if (playing) this.play(name);
  }

  // The tracks that can be heard right now, for the tests.
  audible() {
    if (this.#context?.state !== 'running') return [];
    return [...this.#tracks].filter(([, track]) => track.source).map(([name]) => name);
  }
}
