// The picture of the PC game: every rectangle the legacy code draws, with WebGL. The only program on the graphics card is a picture times a colour,
// which is what OpenGL did for the legacy code without a shader. The game's own light shader is not here.

const FLOATS = 8; // per corner: x, y, two of the picture, four of the colour
const MOST = 4096; // rectangles handed over at once
const SHEET = 2048;
const EDGE = 1;

const VERTEX = `
attribute vec2 position;
attribute vec2 corner;
attribute vec4 tint;
varying vec2 place;
varying vec4 color;
void main() {
  gl_Position = vec4(position.x / 960.0 - 1.0, 1.0 - position.y / 540.0, 0.0, 1.0);
  place = corner;
  color = tint;
}`;

const FRAGMENT = `
precision highp float;
uniform sampler2D pictures;
varying vec2 place;
varying vec4 color;
void main() {
  gl_FragColor = texture2D(pictures, place) * color;
}`;

export class Screen {
  #canvas;
  #gl;
  #room;
  #images = []; // { image, x, y, w, h } by number
  #sheets = {};
  #data = new Float32Array(MOST * 4 * FLOATS);
  // The current picture as a list of parts that share the blending and the filter, so that it can be drawn again without the game.
  #parts = [];
  #count = 0;
  #size = null;

  constructor(canvas, room) {
    this.#canvas = canvas;
    this.#room = room;
    this.#gl = canvas.getContext('webgl', { alpha: false, depth: false, antialias: false, powerPreference: 'high-performance' });
    if (!this.#gl) throw new Error('This browser has no WebGL.');
    canvas.addEventListener('webglcontextlost', (event) => event.preventDefault());
    canvas.addEventListener('webglcontextrestored', () => {
      this.#setUp();
      this.redraw();
    });
  }

  // `files` are the names by number; a missing one is never drawn.
  async load(files) {
    const images = await Promise.all(files.map(async (file) => {
      if (!file) return null;
      const image = new Image();
      image.src = file;
      await image.decode();
      return image;
    }));
    // Rows, the highest first. Around each picture its opposite edge again, because OpenGL repeats a picture there when it smooths.
    const order = images.flatMap((image, number) => (image ? [{ image, number }] : [])).sort((a, b) => b.image.naturalHeight - a.image.naturalHeight);
    let [x, y, row] = [0, 0, 0];
    for (const { image, number } of order) {
      const [w, h] = [image.naturalWidth, image.naturalHeight];
      if (x + w + 2 * EDGE > SHEET) [x, y, row] = [0, y + row, 0];
      this.#images[number] = { image, x: x + EDGE, y: y + EDGE, w, h };
      x += w + 2 * EDGE;
      row = Math.max(row, h + 2 * EDGE);
    }
    if (y + row > SHEET) throw new Error('The pictures do not fit.');
    this.#setUp();
    this.fit();
  }

  #setUp() {
    const gl = this.#gl;
    const program = gl.createProgram();
    for (const [type, source] of [[gl.VERTEX_SHADER, VERTEX], [gl.FRAGMENT_SHADER, FRAGMENT]]) {
      const shader = gl.createShader(type);
      gl.shaderSource(shader, source);
      gl.compileShader(shader);
      gl.attachShader(program, shader);
    }
    gl.linkProgram(program);
    gl.useProgram(program);
    gl.bindBuffer(gl.ARRAY_BUFFER, gl.createBuffer());
    gl.bufferData(gl.ARRAY_BUFFER, this.#data.byteLength, gl.DYNAMIC_DRAW);
    for (const [name, size, offset] of [['position', 2, 0], ['corner', 2, 8], ['tint', 4, 16]]) {
      const place = gl.getAttribLocation(program, name);
      gl.enableVertexAttribArray(place);
      gl.vertexAttribPointer(place, size, gl.FLOAT, false, FLOATS * 4, offset);
    }
    const order = new Uint16Array(MOST * 6);
    for (let i = 0; i < MOST; i++) order.set([0, 1, 2, 0, 2, 3].map((corner) => i * 4 + corner), i * 6);
    gl.bindBuffer(gl.ELEMENT_ARRAY_BUFFER, gl.createBuffer());
    gl.bufferData(gl.ELEMENT_ARRAY_BUFFER, order, gl.STATIC_DRAW);
    gl.enable(gl.BLEND);
    gl.pixelStorei(gl.UNPACK_COLORSPACE_CONVERSION_WEBGL, gl.NONE);
    // The same pictures twice, with sharp pixels and smoothed: the legacy code uses both.
    this.#sheets = { true: this.#sheet(gl.NEAREST), false: this.#sheet(gl.LINEAR) };
    this.#size = null;
  }

  #sheet(filter) {
    const gl = this.#gl;
    const sheet = gl.createTexture();
    gl.bindTexture(gl.TEXTURE_2D, sheet);
    for (const [name, value] of [[gl.TEXTURE_WRAP_S, gl.CLAMP_TO_EDGE], [gl.TEXTURE_WRAP_T, gl.CLAMP_TO_EDGE],
      [gl.TEXTURE_MIN_FILTER, filter], [gl.TEXTURE_MAG_FILTER, filter]]) gl.texParameteri(gl.TEXTURE_2D, name, value);
    gl.texImage2D(gl.TEXTURE_2D, 0, gl.RGBA, SHEET, SHEET, 0, gl.RGBA, gl.UNSIGNED_BYTE, null);
    for (const picture of this.#images) {
      if (!picture) continue;
      const { image, x, y, w, h } = picture;
      // Later copies cover what the earlier ones put into the middle.
      for (const [dx, dy] of [[-w, 0], [w, 0], [0, -h], [0, h], [0, 0]]) this.#copy(image, x, y, w, h, dx, dy);
    }
    return sheet;
  }

  // The picture itself, or the one line of it that comes on the far side of an edge.
  #copy(image, x, y, w, h, dx, dy) {
    const gl = this.#gl;
    if (!dx && !dy) {
      gl.texSubImage2D(gl.TEXTURE_2D, 0, x, y, gl.RGBA, gl.UNSIGNED_BYTE, image);
      return;
    }
    const line = document.createElement('canvas');
    [line.width, line.height] = dx ? [EDGE, h] : [w, EDGE];
    line.getContext('2d').drawImage(image, dx < 0 ? -(w - EDGE) : 0, dy < 0 ? -(h - EDGE) : 0);
    gl.texSubImage2D(gl.TEXTURE_2D, 0, dx ? (dx < 0 ? x - EDGE : x + w) : x, dy ? (dy < 0 ? y - EDGE : y + h) : y, gl.RGBA, gl.UNSIGNED_BYTE, line);
  }

  // As large as the room allows, at the window's own resolution.
  fit() {
    const [roomWidth, roomHeight] = this.#room();
    const scale = Math.min(roomWidth / 1920, roomHeight / 1080);
    const [width, height] = [1920, 1080].map((side) => Math.max(1, Math.round(side * scale)));
    this.#canvas.style.width = `${width}px`;
    this.#canvas.style.height = `${height}px`;
    // More than the game's own size would only cost time.
    const sharpness = Math.min(devicePixelRatio, 1920 / width);
    const size = [Math.round(width * sharpness), Math.round(height * sharpness)];
    if (this.#size?.join() === size.join()) return;
    [this.#canvas.width, this.#canvas.height] = size;
    this.#gl.viewport(0, 0, ...size);
    this.#size = size;
    this.redraw();
  }

  begin() {
    this.#parts = [];
    this.#count = 0;
  }

  // One rectangle. Called by the game through pcPage.
  quad(number, sharp, glow, x0, y0, x1, y1, x2, y2, x3, y3, u0, v0, u1, v1, r, g, b, a) {
    const { x, y, w, h } = this.#images[number];
    let part = this.#parts.at(-1);
    if (!part || part.sharp !== sharp || part.glow !== glow || part.quads === MOST) {
      part = { sharp, glow, from: this.#count, quads: 0 };
      this.#parts.push(part);
    }
    if ((this.#count + 1) * 4 * FLOATS > this.#data.length) {
      const more = new Float32Array(this.#data.length * 2);
      more.set(this.#data);
      this.#data = more;
    }
    const data = this.#data;
    let at = this.#count * 4 * FLOATS;
    const left = (x + u0 * w) / SHEET;
    const top = (y + v0 * h) / SHEET;
    const right = (x + u1 * w) / SHEET;
    const bottom = (y + v1 * h) / SHEET;
    data[at++] = x0; data[at++] = y0; data[at++] = left; data[at++] = top; data[at++] = r; data[at++] = g; data[at++] = b; data[at++] = a;
    data[at++] = x1; data[at++] = y1; data[at++] = right; data[at++] = top; data[at++] = r; data[at++] = g; data[at++] = b; data[at++] = a;
    data[at++] = x2; data[at++] = y2; data[at++] = right; data[at++] = bottom; data[at++] = r; data[at++] = g; data[at++] = b; data[at++] = a;
    data[at++] = x3; data[at++] = y3; data[at++] = left; data[at++] = bottom; data[at++] = r; data[at++] = g; data[at++] = b; data[at++] = a;
    part.quads++;
    this.#count++;
  }

  get quads() {
    return this.#count;
  }

  // Draws the rectangles collected since begin(), also a second time when the window changes while the game stands still.
  redraw() {
    const gl = this.#gl;
    gl.clearColor(0, 0, 0, 1);
    gl.clear(gl.COLOR_BUFFER_BIT);
    for (const { sharp, glow, from, quads } of this.#parts) {
      gl.bindTexture(gl.TEXTURE_2D, this.#sheets[sharp]);
      gl.blendFunc(gl.SRC_ALPHA, glow ? gl.ONE : gl.ONE_MINUS_SRC_ALPHA);
      gl.bufferSubData(gl.ARRAY_BUFFER, 0, this.#data.subarray(from * 4 * FLOATS, (from + quads) * 4 * FLOATS));
      gl.drawElements(gl.TRIANGLES, quads * 6, gl.UNSIGNED_SHORT, 0);
    }
  }
}
