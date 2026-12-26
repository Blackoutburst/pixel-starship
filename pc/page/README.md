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

The game is 1920x1080 whatever the window. `view` is the same object each time.

A bot made in Java against `../sim` sees the same game. If it uses other numbers than these, they have to be calculated from `view` in its file.

**A new recording:** `node tools/runs.mjs 100 200 site/best-run.json` plays seeds 100 to 200 with the bot in `bot.json` and keeps the best. The file has the
seed, score, frames and `keys`: keys, for how many frames, keys, for how many frames, and so on.

## Compared with the original

`report/`: left Blackout's own program on "low", right the page, for the same seed and frame.
`run-1.jpg` (frames 900, 1940 with the yellow warning, 3700 with the red one) and `run-2.jpg` (4120, 8000, 10900) are the recorded run, seed 127.
`ultimate.jpg` (2075, 4116, 5900) is seed 7 with shields and ultimate power given for the test. `page.jpg` and `phone.jpg` are the page.

- The state of the game was the same after every one of the 10935 frames of the recorded run, in the original program, in the simulation and on the page.
- 23 pictures at 1920x1080 were compared: 93.9% to 99.0% of the pixels are exactly the same. The others are nearly all single pixels at the edges of
  turned or enlarged pictures, where two OpenGL programs round differently, and the last digit of a colour.

To repeat it: `node tools/trace.mjs site/best-run.json ../target/best.txt`, then in `..`
`JAVA_OPTIONS="-Dlight=1 -Dshots=900,3700 -DshotsTo=/some/folder" test/original.sh target/best.txt` for the original and
`node page/tools/shots.mjs target/best.txt 900,3700 /another/folder` for the page.

What differs from the original:

- The page paints at the size of the window, up to 1920x1080. Smaller, the pixels and letters are not all equally large.
- "Game Over" can appear one frame earlier. The page's own text and button stand below it.
- "High Score" is the best since the page was opened, separately for live runs and the recording.
- Sound effects are only played at speeds 1 and 4, and one that starts twice between two pictures is heard once. Music and effects are MP3 and not WAV.
- Every run is like the first after opening the game (see `../README.md`, "Only after a restart with R").
- Light setting, pause menu, gamepad and French are left out.

## Speed

`node tools/measure.mjs` builds a very full screen: 191 shots, 1123 rectangles. Game, bot and list of rectangles took 6 ms per frame (95% under 52 ms), on a
computer with 8 threads that was so busy with other work that a program got only a quarter to half of one core. On the same computer painting took
299 ms, because it has no graphics card and the processor did it. **How smooth it is on a real graphics card has not been measured.** There are 5.4
screens full of pixels to paint in that frame.

## Files with an author

| | |
|---|---|
| `song/extra.mp3` from `legacy/song/extra.wav` | the file says: artist **FlandresOldWorld**, title "MS Alice's 2nd Theme: The Grimoire of Alice". Not Blackout's |
| the 14 sound effects in `song/` | the files only say "FL Studio 12", the program they were made with |
| `res/font.png`, drawn from `legacy/res/font.ttf` | the font is **Pixeled** by **OmegaPC777**, 2016, with the "FontStruct Non-Commercial License", as the font file says. The font file itself is not on the page |
| the other pictures in `res/` | the files of `legacy/res`; who made them is not written there |
