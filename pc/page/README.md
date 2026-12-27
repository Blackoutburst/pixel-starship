# Watch a bot play Extra of the PC game

The page `/pixel-starship/pc-bot/`: a bot plays the Extra difficulty of Blackout's 2018 PC game, live in the browser. The bot is `untrained.net+rule`: its weights are set by hand, it looks ahead, and it was not trained (ticket #19). There is no way to play it
yourself. Nothing runs on a server and nothing is stored in the browser.

```
mvn -f web/pom.xml package     # the site; from the repo's folder
pc/page/build.sh               # adds pc-bot/ to web/target/pixel-starship
pc/page/test.sh                # tests; needs Node and Chromium as ../../test.sh
```

Without the second command the site is the same as before and has no `pc-bot/`.

**Without the music:** `pc/page/build.sh --no-music` leaves out `song/extra.mp3`, which is not Blackout's own (see the end). The page does not ask for it then,
and the sound effects and the sound button work as always. Without the option the music is there.

## How it works

The rules are the classes of `../sim`, that is the untouched files of `../../legacy`. **The picture comes from the legacy files too**: their own `render()`,
`light()`, `Camera.background()` and `Quads.java` run in the browser. `java/` only has what stands behind them.

| | |
|---|---|
| `java/org/lwjgl/opengl/GL11.java` | takes the OpenGL calls of the legacy code: position, turning, colour, blending, sharp or smoothed pixels |
| `java/pc/ExtraGame.java` | one frame in the order of `legacy/Game/Update.java`, with the drawing |
| `java/pc/page/Main.java` | what the page can call, and the light setting |
| `../rl/`, `java/pcrl/Trained.java` | the bot's own Java files, and the door to them. `java/pcrl/Ppo.java` and `Improve.java` are empty stand-ins (see below) |
| `java/Entity/Look.java` | what a bot may see |
| `java/Game/` | pictures, letters, music and sound effects go to the page |
| `build/FontPicture.java` | draws the letters of `legacy/res/font.ttf` as Slick does in the original |
| `site/js/screen.js` | paints the rectangles with WebGL |
| `site/js/run.js` | a run: the bot or a recording holds the keys |
| `site/js/panel.js`, `main.js`, `sound.js` | footer, page, sound. Style sheet, clock and timer are those of the existing bot page |
| `site/js/music.js` | the music's name, or nothing after `--no-music` |
| `site/bot.json`, `site/bots/` | the bot: `trained.js` (the file keeps its old name) and its weights `trained.json`; `dodge.js` is the simple one from before, now only an example |
| `site/best-run.json` | the recording |

**Light.** The game has four settings: off, low, medium and ultra. The page uses **low**, the one a newly installed game has: each light is four pieces of
`light.png`. Medium also uses only pictures, ten large ones for each light. **To change it, write `MEDIUM` instead of `LOW` in the line `LIGHT = LOW` of
`java/pc/page/Main.java`** and build again; nothing else has to change. `report/light-low.jpg` and `report/light-medium.jpg` show the same frame with both.
Medium hands over nearly twice as many rectangles (773 instead of 401 there), and larger ones. Ultra is the shader; it is not in the page and cannot be chosen, and
visitors have no setting for the light. (WebGL cannot draw without a program on the graphics card. The page's only one multiplies a picture with a colour.)

**WebAssembly.** The page needs WebAssembly GC, but no browser flag. It is built with TeaVM 0.14.1; newer versions write exceptions in a form that
Chromium only knows since 137.

## Another bot

A bot is a JavaScript file. Copy it into `pc-bot/bots/` and change `pc-bot/bot.json`; nothing has to be built again.

| `bot.json` | |
|---|---|
| `name` | for the title: "*A bot* is playing Extra, live" |
| `module` | the bot's file |
| `settings` | a JSON file for it, such as weights, or `null` |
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

The game is 1920x1080 whatever the window. `view` is the same object each time. If the bot throws an error, the page says "The bot cannot play live." and does
not ask it again until somebody presses Restart or Live run.

A bot made in Java against `../sim` sees the same game. If it uses other numbers than these, they have to be calculated from `view` in its file.

The function also gets the game's functions as a second argument. Only the bot uses them, see below.

### The bot: `untrained.net+rule` (tickets #10, #17, #18, #19)

A network whose weights are **set by hand and not trained**, with a look-ahead and a rule written by hand. Training was tried (ticket #10 and later) and did not beat it:
on 100 seeds unused before it averaged 119765 in #17's measure against 118009 for the best trained bot, and in #10 119471 against 115704 for the bot trained there; none of the nine
changes of #18 was shown to beat it. **It is the bot's own Java code, compiled into `game.wasm` with the game**; nothing was written again for the page. `../rl/bot` and `../rl/game` are
the files of branch `agent/starship-shields/t18`, commit 325beaa, unchanged and in the same places: `Bot`, `Count`, `Env`, `Sim`, `RlGame` and `RlGame`'s helper `Entity/Copy.java` (it is
compiled but never called by the page), and the older files of #10 that did not change. The training, its results and its README are not on this branch. `site/bots/trained.json` is
`pc/rl/results/round3/bot-untrained.json` of that commit.

- **It sees every frame**, also those the page does not draw: `Main.frame` plays each one through the bot's `RlGame.frame`, which watches it.
- **It sees only its `Screen`**, filled by `RlGame.look`. It does not use the page's `view`.
- **It chooses every 6 frames** (`"every": 6, "delay": 0`), and `trained.js` holds each choice in the 6 frames after that. In the first 6 it stays and fires. So a
  seed gives the same run here as there.

`test.sh` compares 1500 choices of seed 1153 with Java at every speed and in Node, there with all bits of the network's input at every tenth choice. Whole runs take minutes:

```
node test/whole-runs.mjs 1153:1 1156:64     # seed:speed in Chromium, against test/java-runs.json
java -Dpc.game=../target/classes/ -cp ../target/bot:../target/classes pcrl.Choices site/bots/trained.json 1153 > choices.txt   # after test.sh
node test/same-input.mjs choices.txt 1153 whole     # plays on to the death after the last choice
```

Compared choice by choice to the death, without a difference (ticket #19): in Chromium seed 1153 (132485 points, 52150 frames) at 1x with every frame drawn, 1156 (132164) at 64x and
8001 (115017, 50711 frames) at 16x; in Node 1153, 1156, 1108 (131485, 53466 frames), 8001 and 8003 (132580, 52774 frames), every bit of the input at every tenth choice included.

`java-runs.json` has seeds 1153, 1156, 1108, 8001 and 8003 played in Java by `pcrl.Choices` (`flown` is the direction in force at each choice). Seeds 1153, 1156 and 1108 are in #10, round 3's
stored results (`pc/rl/results/round3/final/eval-round3-untrained-net-rule.csv`) and have the same score and frames there.

**The recording** is seed 1153, the best of the 100 runs of #10, round 3 (seeds 1101 to 1200: 132485 points, 52150 frames; the mean of the 100 is 119471). It was played again with this page's bot
(`node tools/runs.mjs 1153 1153 site/best-run.json`, then `about`, `runs`, `mean` and `meanFrames` set by hand from that file) and has the same score and frames.

**A new recording:** `node tools/runs.mjs 100 130 site/best-run.json` plays seeds 100 to 130 with the bot in `bot.json` and keeps the best. The file has the
seed, score, frames and `keys`: keys, for how many frames, keys, for how many frames, and so on.

**The stand-ins:** `java/pcrl/Ppo.java` and `java/pcrl/Improve.java` are empty classes (every method throws). `Bot.NetBot` in `pc/rl/bot` names `Ppo` and `Improve` in its sampling branch (`sharp > 0`), which the page never runs, but it does not compile without them. They are not the real classes. If the real `Ppo` and `Improve` ever come into `pc/rl/bot`, the page build fails with "duplicate class": delete the two stand-ins then.

## Compared with the original

`report/`: left Blackout's own program on "low", right the page, for the same seed and frame.
`run-1.jpg` (frames 900, 1940 with the yellow warning, 3700 with the red one) and `run-2.jpg` (4120, 8000, 10900) are the first recorded run, seed 127 (in commit
ba3b6cc). `light-low.jpg` and `light-medium.jpg` are frame 12500 of the second, seed 128 (commit f0acec8). The pictures of the page also show the simple bot.
`ultimate.jpg` (2075, 4116, 5900) is seed 7 with shields and ultimate power given for the test. `page.jpg` and `phone.jpg` are the page.

- The state of the game was the same after every one of the 14145 frames of the second recorded run, in the original program (with light low and with medium), in the
  simulation and in the page's game file. Before that also for the 10935 frames of the first recording.
- 23 pictures at 1920x1080 were compared: 93.9% to 99.0% of the pixels are exactly the same. The others are nearly all single pixels at the edges of
  turned or enlarged pictures, where two OpenGL programs round differently, and the last digit of a colour.
- Five late pictures (8000 to 13800) of the second recording: 95.5% to 96.4% exactly the same with low, 82.1% to 88.8% with medium. More than 8 of 255 apart
  are 0.5% to 0.7% of the pixels in both.

To repeat it: `node tools/trace.mjs site/best-run.json ../target/best.txt`, then in `..`
(`-Dlight=2` for medium) `JAVA_OPTIONS="-Dlight=1 -Dshots=900,3700 -DshotsTo=/some/folder" test/original.sh target/best.txt` for the original and
`node page/tools/shots.mjs target/best.txt 900,3700 /another/folder` for the page.

What differs from the original:

- The page paints at the size of the window, up to 1920x1080. Smaller, the pixels and letters are not all equally large.
- "Game Over" can appear one frame earlier. The page's own text and button stand below it.
- "High Score" is the best since the page was opened, separately for live runs and the recording.
- Sound effects are only played at speeds 1 and 4, and one that starts twice between two pictures is heard once. Music and effects are MP3 and not WAV.
- Every run is like the first after opening the game (see `../README.md`, "Only after a restart with R").
- Light setting, pause menu, gamepad and French are left out.

## Speed

**The bot late in a run** (`node tools/late.mjs`): frames 50340 to 52150 of the recorded run, up to 327 things on the screen, Chromium 131 on an x64 computer with 4 threads, load 0.6, a whole
core free for the program (the processor's name could not be read there).

| | middle | mean | 95% under | most |
|---|---|---|---|---|
| one choice, every 6 frames | 1.5 ms | 1.67 ms | 2.7 ms | 4.5 ms |
| the page's `view`, every 6 frames | 0.2 ms | 0.20 ms | 0.3 ms | 1.0 ms |
| one frame of the game, not drawn | 0.1 ms | 0.15 ms | 0.2 ms | 0.4 ms |
| one frame with its list of rectangles | 1.1 ms | 1.18 ms | 1.3 ms | 51.6 ms |

A frame needs about 0.5 ms there without drawing (1.5 / 6 + 0.2 / 6 + 0.1). The page at 64x from there, painted in software with no graphics card, played 2.9x for 10 s, with 6.7 pictures a second and
371 ms as the longest wait; a click on Restart was answered in 88 ms. (The numbers before #19, of the bot of #10 on a busy computer, are no longer here.)

`node tools/measure.mjs` (with the simple bot, before #14) builds a very full screen: 191 shots, 1123 rectangles. Game, bot and list of rectangles took 6 ms per frame (95% under 52 ms), on a
computer with 8 threads that was so busy with other work that a program got only a quarter to half of one core. On the same computer painting took
299 ms, because it has no graphics card and the processor did it. **How smooth it is on a real graphics card has not been measured.** There are 5.4
screens full of pixels to paint in that frame.

## Files with an author

| | |
|---|---|
| `song/extra.mp3` from `legacy/song/extra.wav` | the file says: artist **FlandresOldWorld**, title "MS Alice's 2nd Theme: The Grimoire of Alice". Not Blackout's. `build.sh --no-music` leaves it out |
| the 14 sound effects in `song/` | the files only say "FL Studio 12", the program they were made with |
| `res/font.png`, drawn from `legacy/res/font.ttf` | the font is **Pixeled** by **OmegaPC777**, 2016, with the "FontStruct Non-Commercial License", as the font file says. The font file itself is not on the page; the footer names the author |
| the other pictures in `res/` | the files of `legacy/res`; who made them is not written there |
