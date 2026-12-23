// The picture: scales the game's fixed screen to the window and draws its textured rectangles with WebGL.

const FLOATS_PER_CORNER = 8;
const CORNERS = 4;
const MOST_QUADS = 256; // the size of the batches of Gl.java

const VERTEX_SHADER = `
attribute vec2 position;
attribute vec2 corner;
attribute vec4 tint;
varying vec2 place;
varying vec4 color;
void main() {
  gl_Position = vec4(position, 0.0, 1.0);
  place = corner;
  color = tint;
}`;

const FRAGMENT_SHADER = `
precision mediump float;
uniform sampler2D picture;
varying vec2 place;
varying vec4 color;
void main() {
  gl_FragColor = texture2D(picture, place) * color;
}`;

export class Screen {
  #gl;
  #canvas;
  #textures = [null];
  #sources = [null];
  #images = new Map();

  constructor(canvas, width, height) {
    this.#canvas = canvas;
    this.width = width;
    this.height = height;
    const options = { alpha: false, depth: false, antialias: false, powerPreference: 'high-performance' };
    this.#gl = canvas.getContext('webgl', options);
    if (!this.#gl) throw new Error('This browser has no WebGL.');
    this.#setUp();
    canvas.addEventListener('webglcontextlost', (event) => event.preventDefault());
    canvas.addEventListener('webglcontextrestored', () => this.#restore());
    addEventListener('resize', () => this.fit());
    this.fit();
  }

  #setUp() {
    const gl = this.#gl;
    const program = gl.createProgram();
    for (const [type, source] of [[gl.VERTEX_SHADER, VERTEX_SHADER], [gl.FRAGMENT_SHADER, FRAGMENT_SHADER]]) {
      const shader = gl.createShader(type);
      gl.shaderSource(shader, source);
      gl.compileShader(shader);
      gl.attachShader(program, shader);
    }
    gl.linkProgram(program);
    gl.useProgram(program);

    gl.bindBuffer(gl.ARRAY_BUFFER, gl.createBuffer());
    gl.bufferData(gl.ARRAY_BUFFER, MOST_QUADS * CORNERS * FLOATS_PER_CORNER * 4, gl.DYNAMIC_DRAW);
    for (const [name, size, offset] of [['position', 2, 0], ['corner', 2, 8], ['tint', 4, 16]]) {
      const place = gl.getAttribLocation(program, name);
      gl.enableVertexAttribArray(place);
      gl.vertexAttribPointer(place, size, gl.FLOAT, false, FLOATS_PER_CORNER * 4, offset);
    }
    const order = [];
    for (let i = 0; i < MOST_QUADS * CORNERS; i += CORNERS) order.push(i, i + 1, i + 2, i + 2, i + 1, i + 3);
    gl.bindBuffer(gl.ELEMENT_ARRAY_BUFFER, gl.createBuffer());
    gl.bufferData(gl.ELEMENT_ARRAY_BUFFER, new Uint16Array(order), gl.STATIC_DRAW);

    gl.enable(gl.BLEND);
    // Android gives OpenGL its pictures with the colour already multiplied by alpha, and without colour correction.
    gl.pixelStorei(gl.UNPACK_PREMULTIPLY_ALPHA_WEBGL, true);
    gl.pixelStorei(gl.UNPACK_COLORSPACE_CONVERSION_WEBGL, gl.NONE);
  }

  // Phones may take the graphics away while the page is in the background.
  #restore() {
    this.#setUp();
    this.fit();
    this.#sources.forEach((source, id) => {
      if (source === null) return;
      this.#textures[id] = this.#gl.createTexture();
      if (source.name) this.upload(id, source.name);
      this.setFilter(id, source.smooth);
    });
  }

  // As large as the window allows, at the window's own resolution so the pixel art stays sharp.
  fit() {
    const scale = Math.min(innerWidth / this.width, innerHeight / this.height);
    const width = Math.max(1, Math.round(this.width * scale));
    const height = Math.max(1, Math.round(this.height * scale));
    this.#canvas.style.width = `${width}px`;
    this.#canvas.style.height = `${height}px`;
    this.#canvas.width = Math.round(width * devicePixelRatio);
    this.#canvas.height = Math.round(height * devicePixelRatio);
    this.#gl.viewport(0, 0, this.#canvas.width, this.#canvas.height);
  }

  // A place in the window, in game coordinates.
  toGame(clientX, clientY) {
    const box = this.#canvas.getBoundingClientRect();
    return [(clientX - box.left) * this.width / box.width, (clientY - box.top) * this.height / box.height];
  }

  async load(names) {
    await Promise.all(names.map(async (name) => {
      const image = new Image();
      image.src = `drawable/${name}.png`;
      await image.decode();
      this.#images.set(name, image);
    }));
  }

  // The removed ad button's pictures are the only ones missing.
  imageSize(name) {
    const image = this.#images.get(name);
    return image ? [image.naturalWidth, image.naturalHeight] : [1, 1];
  }

  createTexture() {
    this.#sources.push({ name: null, smooth: true });
    return this.#textures.push(this.#gl.createTexture()) - 1;
  }

  upload(id, name) {
    const gl = this.#gl;
    this.#sources[id].name = name;
    gl.bindTexture(gl.TEXTURE_2D, this.#textures[id]);
    gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_S, gl.CLAMP_TO_EDGE);
    gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_T, gl.CLAMP_TO_EDGE);
    const image = this.#images.get(name) ?? new ImageData(1, 1);
    gl.texImage2D(gl.TEXTURE_2D, 0, gl.RGBA, gl.RGBA, gl.UNSIGNED_BYTE, image);
  }

  setFilter(id, smooth) {
    const gl = this.#gl;
    const filter = smooth ? gl.LINEAR : gl.NEAREST;
    this.#sources[id].smooth = smooth;
    gl.bindTexture(gl.TEXTURE_2D, this.#textures[id]);
    gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MIN_FILTER, filter);
    gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MAG_FILTER, filter);
  }

  clear(red, green, blue) {
    this.#gl.clearColor(red, green, blue, 1);
    this.#gl.clear(this.#gl.COLOR_BUFFER_BIT);
  }

  // The blend numbers are OpenGL's, which WebGL shares.
  drawQuads(texture, blendSource, blendDestination, corners, quads) {
    const gl = this.#gl;
    gl.bindTexture(gl.TEXTURE_2D, this.#textures[texture]);
    gl.blendFunc(blendSource, blendDestination);
    gl.bufferSubData(gl.ARRAY_BUFFER, 0, corners.subarray(0, quads * CORNERS * FLOATS_PER_CORNER));
    gl.drawElements(gl.TRIANGLES, quads * 6, gl.UNSIGNED_SHORT, 0);
  }
}
