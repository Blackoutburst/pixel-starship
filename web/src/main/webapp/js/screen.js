// The picture: scales the game's fixed screen to the window and draws its textured rectangles with WebGL. All of the
// game's small pictures are packed into one texture, so a whole frame takes only a few draw calls.

const FLOATS_PER_CORNER = 8;
const CORNERS = 4;
const MOST_QUADS = 1024; // the size of the batches of Gl.java

const SHEET_WIDTH = 1024;
const GAP = 2; // free pixels between two pictures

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
precision highp float;
uniform sampler2D pictures;
varying vec2 place;
varying vec4 color;
void main() {
  gl_FragColor = texture2D(pictures, place) * color;
}`;

export class Screen {
  #gl;
  #canvas;
  #pictures = new Map(); // name -> { image, x, y }
  #sheetHeight = 0;
  #room;

  // `room` gives the width and height the picture may take up: the whole window, unless the page says otherwise.
  constructor(canvas, width, height, room = () => [innerWidth, innerHeight]) {
    this.#canvas = canvas;
    this.#room = room;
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
    this.#fillSheet();
    this.fit();
  }

  // As large as the room allows, at the window's own resolution so the pixel art stays sharp.
  fit() {
    const [roomWidth, roomHeight] = this.#room();
    const scale = Math.min(roomWidth / this.width, roomHeight / this.height);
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
    const images = await Promise.all(names.map(async (name) => {
      const image = new Image();
      image.src = `drawable/${name}.png`;
      await image.decode();
      return { name, image };
    }));
    // Rows of pictures, the tallest first.
    images.sort((a, b) => b.image.naturalHeight - a.image.naturalHeight);
    let x = GAP;
    let y = GAP;
    let rowHeight = 0;
    for (const { name, image } of images) {
      if (x + image.naturalWidth + GAP > SHEET_WIDTH) {
        x = GAP;
        y += rowHeight + GAP;
        rowHeight = 0;
      }
      this.#pictures.set(name, { image, x, y });
      x += image.naturalWidth + GAP;
      rowHeight = Math.max(rowHeight, image.naturalHeight);
    }
    this.#sheetHeight = y + rowHeight + GAP;
    this.#fillSheet();
  }

  #fillSheet() {
    const gl = this.#gl;
    gl.bindTexture(gl.TEXTURE_2D, gl.createTexture());
    gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_S, gl.CLAMP_TO_EDGE);
    gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_T, gl.CLAMP_TO_EDGE);
    gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MIN_FILTER, gl.NEAREST);
    gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MAG_FILTER, gl.NEAREST);
    gl.texImage2D(gl.TEXTURE_2D, 0, gl.RGBA, SHEET_WIDTH, this.#sheetHeight, 0, gl.RGBA, gl.UNSIGNED_BYTE, null);
    for (const { image, x, y } of this.#pictures.values()) {
      gl.texSubImage2D(gl.TEXTURE_2D, 0, x, y, gl.RGBA, gl.UNSIGNED_BYTE, image);
    }
  }

  // Size and place of a picture: width, height, then its left, top, right and bottom edge in the texture. The removed
  // ad button's pictures are the only ones missing; they get the empty corner.
  picture(name) {
    const { image, x, y } = this.#pictures.get(name) ?? { image: { naturalWidth: 1, naturalHeight: 1 }, x: 0, y: 0 };
    const { naturalWidth: width, naturalHeight: height } = image;
    // A hair inside, so that rounding never picks up the pixel next door.
    const inside = 1 / 64;
    return [
      width, height,
      (x + inside) / SHEET_WIDTH, (y + inside) / this.#sheetHeight,
      (x + width - inside) / SHEET_WIDTH, (y + height - inside) / this.#sheetHeight,
    ];
  }

  clear(red, green, blue) {
    this.#gl.clearColor(red, green, blue, 1);
    this.#gl.clear(this.#gl.COLOR_BUFFER_BIT);
  }

  // The blend numbers are OpenGL's, which WebGL shares.
  drawQuads(blendSource, blendDestination, corners, quads) {
    const gl = this.#gl;
    gl.blendFunc(blendSource, blendDestination);
    gl.bufferSubData(gl.ARRAY_BUFFER, 0, corners.subarray(0, quads * CORNERS * FLOATS_PER_CORNER));
    gl.drawElements(gl.TRIANGLES, quads * 6, gl.UNSIGNED_SHORT, 0);
  }
}
