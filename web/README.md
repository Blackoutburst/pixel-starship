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

- **The bot**: a trained network and a rule written by hand. For each of the nine directions the page counts how many shields
  the best way from there will cost in the next 1.3 seconds; the rule allows only the cheapest directions, and the network
  chooses among those. The count knows what is on the screen and remembers when each enemy on it fired, as a player who
  watches would. In training, on 100 seeds from score 0 with every upgrade, it got 933582 points on average (805807 to
  991560), about 4 h 19 min of play. Most of that is the rule's work. **It does not die only when the game is impossible**: of
  50 deaths that were searched, at least 24 could have been avoided.
- **Live run**: the bot decides in the browser. It looks 10 times a second (every 6 frames) and what it chooses
  works 6 frames later, with the same keys and speed as a player's keyboard, as in its training. Every run is new and has
  every shop upgrade. Its first 80 to 120 seconds are quiet, so they are really played, but shown at high speed. That takes
  at most 10 seconds; a device that has not got to the first enemy by then goes on at normal speed from where it is.
- **Recorded best**: the keys of the best of those 100 runs, seed 1092: 991560 points, 4 h 35 min at normal speed. It has to be
  played from the start, so its end is at least 4 minutes away at speed 64, longer on a slow device. Loaded on the first click.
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
| `src/main/webapp/bot/best-run.json` | the recorded run; `RecordedKeys` in `run.js` says how to read it |
| `src/main/webapp/bot/js/features.js` | the bot's whole input: 233 numbers made from what is on the screen |
| `src/main/webapp/bot/js/damage.js`, `reach.js`, `rhythm.js` | parts of it: the hit count, the room that is left, when each enemy fires next |
| `src/main/webapp/bot/js/policy.js` | the network, the rule, and the check that `bot.json` fits this page |
| `src/main/webapp/bot/js/run.js`, `main.js`, `panel.js` | when the bot looks and presses, the page, its buttons |
| `src/main/java/web/BotMain.java`, `web/bot`, `web/build/BotCalls.java` | the game for this page, a program of its own (`bot/js/game.js`), so the normal game's file stays the same |

`BotCalls` lets the two random generators the game keeps for good start again with each run, or a recording could only be
played once. `BurntOut` takes finished sparks out of a list where the original leaves thousands; nothing looks different, but
fast speeds need it. For the same reason enemies far beyond the right edge are not compared with the player's shots
(`ShotsNear`), and nothing is prepared for drawing in a frame that is not shown (`BotRender`). The runs stay the same.

**A better bot.** The training is not in this branch (ticket #4, `rl/`; the bot here is `rl/results/round6/best.net` with the
rhythm). Replace `bot.json` with the new export. The page checks format, size, count, rule and the examples in the file, and
says what is wrong if they do not fit. If the input has changed, change `features.js` and the files it uses with it. The tests compare with this
bot, so also replace `best-run.json` and the files in `test/data`. `test/training/rl/PageData.java` makes them all: compile it
against the training's `rl/target/bot`, run it with `-Drl.game=rl/target/game`:

```
PageData weights rl/results/round6/best.net page.net            # the frozen bot: round 6 and the rhythm
rl.Main export --bot page.net --out bot.json                    # the training's own command
PageData recording "rl/results/final-round6+rhythm.json" best-run.json
PageData looks page.net "rl/results/final-round6+rhythm.json" training-looks.jsonl.gz 90 2000 300000 700000 950000 -540
PageData run page.net fresh 1001 training-run-fresh-1001.json   # and 1002, 1003
```

`node web/test/whole-runs.mjs` lets the page's bot play four whole runs with every upgrade and compares the scores with the
training's. It takes several minutes, so it is not part of `test.sh`. The scores of this bot are also in the tests and above.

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
| ![The bot, live](report/bot-live.png) | ![The recorded run](report/bot-recorded.png) |
| ![The bot on a phone](report/bot-phone.png) | |
| ![Halloween menu](report/halloween-menu.png) | ![Halloween run](report/halloween-run.png) |

The first seconds of a visit to the bot page once it has loaded, before and after the black start was fixed, on a busy computer:

![Before and after](report/bot-start-before-after.png)
