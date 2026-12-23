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
| ![Halloween menu](report/halloween-menu.png) | ![Halloween run](report/halloween-run.png) |
