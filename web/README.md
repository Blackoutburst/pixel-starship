# Pixel Starship in the browser

Blackout's Android game from 2020, running as a static page. The game is his recovered Java code from `../code`,
compiled to JavaScript with [TeaVM](https://teavm.org). His pictures and music are used as they are.

## Build

```
mvn -f web/pom.xml package
```

Needs JDK 17 and Maven 3.6 or newer. The result is `web/target/pixel-starship/`: static files that can be put in any
folder of any web server. Opening `index.html` from disk does not work, browsers do not allow that for modules.

`./test.sh` in the repo root builds and runs all tests. It also needs Node and playwright-core with Chromium; see the top
of that file.

## Controls

| | |
|---|---|
| Mouse or finger | drag anywhere to move the ship, as on the phone |
| WASD / ZQSD (same keys, by position), arrows | move the ship |
| Left Shift | half speed |
| Escape | pause and continue |
| R | restart, on the death screen |

## Watch the bot play

`bot/` beside the game (`.../pixel-starship/bot/`, with the slash at the end) is a page where a trained bot plays the real
game: same art, sound and rules, built by the same command. Nothing runs on a server.

- **Live run**: the bot's network decides in the browser. It looks 10 times a second (every 6 frames) and what it chooses
  works 6 frames later, with the same keys and speed as a player's keyboard, as in its training. Every run is new and has
  every shop upgrade. Its first 80 to 120 seconds are quiet, so they are really played, but shown at high speed. That takes
  at most 10 seconds; a device that has not got to the first enemy by then goes on at normal speed from where it is.
- **Recorded best**: the keys of its best of 100 runs without any upgrade, seed 17: 20570 points, 5:42 at normal speed. Its
  record with every upgrade is 498760, but that is 2 h 18 min long and has to be played from the start.
- Speeds 1, 4, 16 and 64. A device that cannot keep up plays slower and says how fast it is. Click the picture, or press
  Escape, to pause; R starts again.
- To start quickly, the page leaves out the pictures of the menus and the shop (`NOT_NEEDED` in `main.js`) and loads the
  music after the first picture. `test/bot-start.test.mjs` fails when the picture is black or stands still at the start, after
  a restart, after a death or in the recording, also on a processor 6 times as slow.

**Tested** in Chromium on Linux with software drawing, with a mouse, and with touch on a phone-sized screen that Chromium
imitates. **Not tested**: real phones and tablets (Android or iPhone), Safari, Firefox, and other browsers.

**The player's saved data is safe from it.** The page never uses the browser's storage; the game gets a save that only exists
while the page is open. `test/bot.test.mjs` checks this with a filled save.

| | |
|---|---|
| `src/main/webapp/bot/bot.json` | the trained weights, exactly as the training exports them |
| `src/main/webapp/bot/best-run.json` | the recorded run |
| `src/main/webapp/bot/js/features.js` | the bot's whole input: 176 numbers made from what is on the screen |
| `src/main/webapp/bot/js/policy.js` | the network, and the check that `bot.json` fits this page |
| `src/main/webapp/bot/js/run.js`, `main.js`, `panel.js` | when the bot looks and presses, the page, its buttons |
| `src/main/java/web/BotMain.java`, `web/bot`, `web/build/BotCalls.java` | the game for this page, a program of its own (`bot/js/game.js`), so the normal game's file stays the same |

`BotCalls` lets the two random generators the game keeps for good start again with each run, or a recording could only be
played once. `BurntOut` takes finished sparks out of a list where the original leaves thousands; nothing looks different, but
fast speeds need it.

**A better bot.** The training is not in this branch (ticket #4, `rl/`). Replace `bot.json` with the new export. The page
checks format, size and the examples in the file, and says what is wrong if they do not fit. If the input has changed, change
`features.js` with it. The tests compare with the old bot, so also replace
- `test/data/training-looks.jsonl`: one of the export's `examples` per line, as many as you like, at least 5;
- `test/data/training-run-upgraded.json`: a recording of the new bot with every upgrade, 15000 frames or more;
- `best-run.json`: a recording of a whole run of the new bot. The scores of the old one are also in the tests and above.

## How it fits together

- `src/main/java/android`, `javax`, `com/google`: small stand-ins for the Android classes the game calls. The two
  `com/google` files only hold plain words and one number that the decompiler wrote as Google constants.
- `src/main/java/com/blackoutburst`: replacements for three recovered files (`MainActivity`, `AdButton`, `R`), and
  `KeyboardShip`, the keyboard control.
- `src/main/java/web`: starts the game; `Gl.java` turns the game's OpenGL ES 1 calls into WebGL.
  `build/PlatformCalls.java` redirects `System.nanoTime` and `System.exit` at compile time.
- `src/main/webapp`: the page: clock, touch, keys, drawing, music, saved files.

## Numbers to tune

- **Keyboard speed**: `KeyboardShip.SPEED`, 600/1080 screen heights per second. The game's screen is 1920x1080, so that
  is 10 pixels per frame, 600 per second: 1.8 s for the full height, 1.6 s for the ship from edge to edge.
  `KeyboardShip.SLOW` is the half for left Shift.
- **Screen size**: `MainActivity.width/height`, and the same numbers in `main.js`. The original's sizes and most of its
  speeds follow from the phone's screen, so this changes how the game plays. At 1920 wide the flight goes from 8 to at
  most 21 pixels per frame.
- **Frame rate**: 60 ticks per second in `ticks.js`. The original has no frame limit or clock: it draws one step per
  screen refresh (Android's default for `GLSurfaceView`) and moves everything by fixed steps. Phones of 2020 mostly had
  60 Hz screens. That makes 60 a conclusion, not something written in the code.

## Halloween

`TextureLoader` and `ParticlesManager` look at the device's date when the game starts. On 30 October, 31 October and
1 November the pumpkins, the haunted houses, the orange texts and other star colours are used. To see it on another day,
change the date of the computer and reload.

## Different from the Android version

- The ad button is gone. The death screen opens the way the original looked after that button was used.
- Exit cannot close a browser tab. It stops the game and shows a Play button that starts it again.
- Only the first finger counts. On the phone, lifting the first of two fingers made the ship jump.
- Every picture has sharp pixels at once. In the original each was smoothed in the first frame it appeared.

## Bugs in the original, kept as they are

- Ships 6 to 9 and shield 6 are not remembered as bought. The one in use stays, but after a new visit to the shop the
  others cost 5000 (or 3000) again. The purchase is never stored (`BuyButtonVisual.update`), and `GameCore.readStat`
  reads all five from the place of shield 5. So buying shield 5 also unlocks these four ships and shield 6 after a
  restart.
- Shield 6 is invisible on low quality (`EntityPlayer.render` has no case for it).
- Leaving a run through pause and Exit loses its coins and crystals. A new high score is then only saved with the next
  death or purchase.
- When an asteroid hits the shield, its coins appear where the asteroid goes next, not where it was.
- Each power level makes the ship fire a little slower: one salvo every 10 frames at level 1, every 19 at level 10.
- "Game Over" is a bit right of the middle.

## Screenshots

From the browser version, in `report/`.

| | |
|---|---|
| ![Menu](report/menu.png) | ![Run](report/run.png) |
| ![Upgrades](report/shop-upgrades.png) | ![Visuals](report/shop-visuals.png) |
| ![Death](report/death.png) | |
| ![The bot, live](report/bot-live.png) | ![The recorded run is over](report/bot-recorded-end.png) |
| ![The bot on a phone](report/bot-phone.png) | |
| ![Halloween menu](report/halloween-menu.png) | ![Halloween run](report/halloween-run.png) |

The first seconds of a visit to the bot page once it has loaded, before and after the black start was fixed, on a busy computer:

![Before and after](report/bot-start-before-after.png)
