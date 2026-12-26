# Watch a bot play Extra of the PC game

The page `/pixel-starship/pc-bot/`: a bot plays the Extra difficulty of Blackout's 2018 PC game, live in the browser. There is no way to play it
yourself. Nothing runs on a server and nothing is stored in the browser.

```
mvn -f web/pom.xml package     # the site; from the repo's folder
pc/page/build.sh               # adds pc-bot/ to web/target/pixel-starship
pc/page/test.sh                # tests; needs Node and Chromium as ../../test.sh
```

Without the second command the site is the same as before and has no `pc-bot/`.

## How it works

The rules are the classes of `../sim`, that is the untouched files of `../../legacy`. **The picture comes from the legacy files too**: their own `render()`,
`light()`, `Camera.background()` and `Quads.java` run in the browser. `java/` only has what stands behind them.

| | |
|---|---|
| `java/org/lwjgl/opengl/GL11.java` | takes the OpenGL calls of the legacy code: position, turning, colour, blending, sharp or smoothed pixels |
| `java/pc/page/Main.java` | one frame in the order of `legacy/Game/Update.java`, and the light setting |
| `java/Entity/Look.java` | what a bot may see |
| `java/Game/` | pictures, letters, music and sound effects go to the page |
| `build/FontPicture.java` | draws the letters of `legacy/res/font.ttf` as Slick does in the original |
| `site/js/screen.js` | paints the rectangles with WebGL |
| `site/js/run.js` | a run: the bot or a recording holds the keys |
| `site/js/panel.js`, `main.js`, `sound.js` | footer, page, sound. Style sheet, clock and timer are those of the existing bot page |
| `site/bot.json`, `site/bots/` | the bot |
| `site/best-run.json` | the recording |

**Light.** The game has four settings: off, low, medium and ultra. The page uses **low**, the one a newly installed game has: each light is four pieces of
`light.png`. Medium also uses only pictures, ten large ones for each light. Ultra is the shader; it is not in the page, and there is no setting for the
light. (WebGL cannot draw without a program on the graphics card. The page's only one multiplies a picture with a colour.)

**WebAssembly.** The page needs WebAssembly GC, but no browser flag. It is built with TeaVM 0.14.1; newer versions write exceptions in a form that
Chromium only knows since 137.

## Another bot

A bot is a JavaScript file. Copy it into `pc-bot/bots/` and change `pc-bot/bot.json`; nothing has to be built again.

| `bot.json` | |
|---|---|
| `name` | for the title: "*A bot* is playing Extra, live" |
| `module` | the bot's file |
| `settings` | a JSON file for it, such as trained weights, or `null` |
| `every` | it decides every so many frames (60 frames are a second) |
| `delay` | its keys work so many frames after it looked, 0 for at once |
| `how` | one or two sentences about it, for the footer |
| `usual` | `{ "score": ..., "frames": ... }`, for "Usually it gets about ..."; may be left out |

The file exports one function. It gets the content of `settings` once for every run and gives back an object with `choose(view)`, which returns the
keys to hold, added up: up 1, down 2, left 4, right 8, half speed 16, fire 32.

| `view` | |
|---|---|
| `things`, `count` | 8 numbers for each thing **on the screen**: kind, x, y, width, height, hits left, movement per frame sideways and down. Kinds as in `../sim/Entity/Peek.java`. In enemies the movement up and down is 0 because it is not known |
| `score`, `shield`, `power` | |
| `distance`, `flight` | how far the picture has moved, and how many pixels it moves per frame |
| `cross`, `crossX`, `crossY` | the giant ship's red cross: 0 not there, 1 follows the ship, 2 stays where the beams will go |

The screen is 1920x1080. `view` is the same object each time.

A bot made in Java against `../sim` sees the same game. If it uses other numbers than these, they have to be calculated from `view` in its file.

**A new recording:** `node tools/runs.mjs 100 200 site/best-run.json` plays seeds 100 to 200 with the bot in `bot.json` and keeps the best. The file has the
seed, score, frames and `keys`: keys, for how many frames, keys, for how many frames, and so on.

## Compared with the original

`report/`: left Blackout's own program on "low", right the page, for the same seed and frame.
