# The old PC game, Extra difficulty, without a window

Blackout's PC game from `../legacy`, as a simulation for training a bot and, later, for a page to watch it. **The rules are the legacy
files themselves**: `build.sh` compiles them as they are, against small stand-ins for the window, the sound and the libraries. There is no second copy
of any rule, and the browser version is made from the same compiled classes.

Extra is complete in the legacy source: the menu entry, start, rules and pictures are all there. The version text is "1.0 Pre 2" (`Game/Update.java:109`).
Whether a later version ever existed cannot be seen from the files.

```
./build.sh                                            # JDK 17 only, a few seconds -> target/classes
java -XX:+UseSerialGC -cp target/classes pc.Speed 5   # frames per second
./test.sh                                             # rules, repeatable runs
./test.sh all                                         # also the browser, and the original program in a window
mvn -f browser/pom.xml process-classes                # after build.sh -> target/browser, 96 kB
```

```java
ExtraGame.start(seed);                       // as if the game was just opened and Extra chosen
boolean alive = ExtraGame.frame(Keys.UP | Keys.FIRE);   // one frame with these keys held
ExtraGame.score(); EntityPlayer.shield; EntityPlayer.up;  // score, shields, power
Peek.things(numbers);                        // kind, x on the screen, y, width, height, hits left; of everything
```

`things` also lists what is still beyond the edge. A fair bot must not use that. The legacy game keeps everything in static fields, so games in
parallel need a class loader each (as `rl/bot/rl/Sim.java` does on the branch of ticket #4) or a process each.

## How it works

| | |
|---|---|
| `build.sh` | which legacy files are compiled, and which are left out |
| `game/` | the stand-ins. `Random`, `System` and `PrintWriter` in package `Entity` take the place of Java's own: a class in the same package goes before `import java.util.*`, so the legacy files need no change |
| `sim/pc/ExtraGame.java` | start and one frame, in the order of `Game/Update.java:14-49` |
| `sim/Entity/Peek.java`, `Ahead.java` | reading the game, and two changes for speed that change no run (tested) |
| `browser/` | the bridge for the browser |
| `test/` | the rule tests, and the original program with our keys, clock and seeds |

Left out and replaced: `Loader`, `PlaySong`, `PlaySound`, `HighScore`, `DisplayManager`, `Init`, `Update`, `Start`, `Quads`, `Light`, `LightManager`, `MyButton`.
The watch page has to draw: `Quads` gets every picture with its place, `TextureLoader` (legacy, used as it is) has the names. It also has to call the
`light()` methods and `Camera.background()`, which the simulation skips because they change nothing.

## Blackout's five rules

| He remembers | The code |
|---|---|
| Upgrades come during the run and can be lost; losing the piercing shot is almost a game over | **Confirmed, except "almost a game over", which the code cannot say.** Only the red power down takes power, one level (`PowerDown.java:25`). Hits never do. Piercing is power 6 and 7 (`Asteroid.java:34`). From 6 you fall to 5, and **a normal power up cannot bring you back** (`PowerUp.java:25` stops at 5): only the gold one can (`GoldPower.java:25`), and after it was taken the next is 75000 to 100000 pixels away, 66 to 88 s |
| A giant ship at the back in both difficulties, cannot be killed, backing into it kills | **Confirmed.** It has no hits to lose and no code compares it with shots. The line is not its front (213 pixels) but **screen x 96**, inside it (`EntityPlayer.java:110`, `:128`). It slides in at x 50000 (normal: 100000) and kills from x 51000 (normal: 102000). Before that the left edge is safe |
| On Extra you may not touch the top or bottom | **Confirmed, but only from x 51000 on**, about 1 minute into the run (`EntityPlayer.java:114-121`). Then y above 54 or below 1026 kills at once, whatever the shield. Before that the edges only stop you |
| On Extra more enemies fire at you | **Confirmed.** 21 enemies instead of 20 at the start, but from x 25000 instead of 50000; the sniper only exists on Extra; 6 more per 1000 points from 1001 instead of 2 per 1000 from 2001. Machine gun and shotgun also fire about twice as often, with faster bullets |
| On Extra the giant ship shoots much more often, and any hit kills at once, ignoring the shield | **More often: confirmed.** It takes aim every 251 frames (4.2 s) instead of every 1501 (25 s). Normal then fires 7 bursts at the same spot, Extra 1. **Ignoring the shield: not what the code says, but nearly what happens.** Each beam takes one shield, but is not used up and hits again in the next frame, and four beams meet at the spot (`BackShipProjectiles.java:32-40`). Staying there, 1 shield is gone in the same frame, 7 shields in 3 frames (0.05 s). A beam that only brushes you can cost less than all. It is the same on normal |

## Every rule of Extra

Lines are in `../legacy/Entity` unless a folder is given. Distances in pixels at 1920x1080. "x" is the distance flown (the ship's place in the world). A check in
`test/java/Entity/RulesTest.java` measures each row marked T on the running game.

| Rule | Where | |
|---|---|---|
| Start: 1 shield, power 2, ship in the middle at 915, 495 | `EntityManager.java:186`, `EntityPlayer.java:47` | T |
| Speed of flight: 10 per frame, +0.002 every frame, at most 19 after 4500 frames | `Game/Camera.java:22-25` | T |
| The ship moves 10 per frame, 5 with left shift; diagonal is not slower | `EntityPlayer.java:68-85` | T |
| Edges and the giant ship's line: see above | `EntityPlayer.java:95-122` | T |
| Ship 90x90. Rocks and shots only hit its middle 45x45; items count for all 90 | `Asteroid.java:87`, `Projectiles/Bullet.java:32`, `Point.java:21` | T |
| Firing: held or pressed, one salvo every 9 + power frames, so **more power fires more slowly** (bug, kept) | `EntityPlayer.java:132-157` | T |
| Shots per salvo at power 0 to 7: 1, 2, 3, 5, 7, 9, 9, 18. At most 15 degrees up or down, at power 7 from 40 down to 45 up | `EntityPlayer.java:305-374` | T |
| Shots fly 60 per frame, 70 at power 7, and are gone at the right edge. At power 7 they bounce off top and bottom | `Projectiles/Lazer.java:18-48` | T (bouncing) |
| A shot takes 1 hit and gives 1 point. From power 6 on it goes on and hits again in every frame it touches, a point each time | `Asteroid.java:31-50`, `SniperEnemy.java:55-82` | T |
| 60 rocks: 60 to 108 big, 1 to 5 hits, drift -1 to 1. Shot, missed or hit by the ship: back 2850 to 7500 further | `EntityManager.java:219-227`, `Asteroid.java:22-124` | T |
| A rock or bullet costs 1 shield; without a shield it kills | `Asteroid.java:88-101`, `Projectiles/Bullet.java:33-42` | T |
| Enemies: 90x90, 5 hits; 7 of each kind start at x 25000 to 100000. They stop at the right edge and stay until shot | `EntityManager.java:228-238`, `SniperEnemy.java:135` | T |
| Enemies only fire at the right edge, and **flying into one does nothing** | the same files: there is no such check | T |
| Shot enemies come back 50000 to 100000 further, from 2000 points on 10000 to 20000 | `SniperEnemy.java:49-54`, `:71` | T |
| Machine gun: 10 up or down per frame, a bullet every 11 frames | `MachineGunEnemy.java:32`, `:135` | T |
| Shotgun: 3 per frame, 5 bullets every 101 frames | `ShotGunEnemy.java:35`, `:135` | T |
| Sniper: 5 per frame, 21 bullets in a row, one per frame, every 71 frames | `SniperEnemy.java:35`, `:138-145` | T |
| Bullets move 3 times their direction sideways but 7 times up and down, so **the sniper does not hit what it aims at** unless you are level with it (bug, kept) | `Projectiles/Bullet.java:18-19` | in the comparison |
| 2 machine guns, 2 shotguns, 2 snipers more at 1001 points and every 1000 after, 50000 to 100000 from the start of the world, **not from the ship** (bug, kept): late in a run they are all at the right edge at once | `EntityManager.java:255-268` | T |
| Giant ship: counts from x 50500. Aims after 267 frames, the spot is fixed after 367, fires 4 beams per frame in frames 434 to 451. Then every 251 frames | `BackShip.java:40-122` | T |
| It aims at the last place before the spot is fixed. 67 frames remain to leave | `BackShip.java:47`, `EntityPlayer.java:514-521` | T |
| Beams move about 50 per frame, also destroy rocks and enemies (no points), and are not used up | `Projectiles/BackShipProjectiles.java:20-40`, `Asteroid.java:71` | T |
| Power up: +1, up to 5. Two, from x 20000, 20000 after taken | `PowerUp.java:25`, `:35` | T |
| Gold power: 6. From 75000 to 100000, the same again after taken | `EntityManager.java:190`, `GoldPower.java:25`, `:35` | T |
| Ultimate power: 7, only with power 6 or more. From 225000 to 300000, 300000 to 400000 after taken | `EntityManager.java:199`, `UltimatePower.java:21-31` | T |
| **After gold was taken once, ultimate power works at any power** (bug, kept): the unused computer player's power stays at 6 | `UltimatePower.java:21`, `PowerDown.java:25` | T |
| Power down: -1. Four, from 100000 to 150000, 20000 further when taken or missed | `EntityManager.java:214-218`, `PowerDown.java:25-50` | T |
| Shield: +1 up to 3. Two, from 10000, 10000 after taken | `Shield.java:25`, `:35` | T |
| Gold shield: 5 shields (not with 6 or 7). From 50000 to 75000, the same after taken | `EntityManager.java:193`, `GoldShield.java:25`, `:35` | T |
| Ultimate shield: 7. From 100000 to 150000, the same after taken | `EntityManager.java:196`, `UltimateShield.java:25`, `:31` | T |
| Point 10, blue point 100. Two each | `Point.java:25`, `XPoint.java:25` | T |
| Missed items come back: normal ones 2850 to 7500 further, gold 7500 to 10000, ultimate 15000 to 20000, blue points 30000 | the `x < -Camera.scrollX` line of each | in the comparison |
| Time alone gives no points | `score` is only changed in the lines above | |
| After death the world runs on, so **shots still flying can add points** (kept; `frame` returns false at the death, the score then is the score of the run) | `Asteroid.java:33` | |

### Only after a restart with R, or a game with the computer player

The original forgets to put some things back. `ExtraGame.start` is always a **newly opened game**; `Keys.RESTART` after a death does what R did.

- The count of the added waves stays (`EntityManager.java:42`, not in `reset()`): after a run with 5 waves, the next run on R gets none before 6001 points. **R makes the next run easier.** T
- The dead ship's place stays for one frame (`EntityPlayer.xc`): the giant ship counts one frame if it was beyond 50500.
- After a game with the computer player, its last place stays a spot that can cost the player's run. Not possible when Extra is played first. Not simulated.

## Frame rate, screen, time

| | Value | Why |
|---|---|---|
| Frames per second | 60 | The game has no clock for movement: one step per picture, and it waits for the screen (`Display/DisplayManager.java:39`). 60 Hz is an assumption, not in the code. On a 144 Hz screen the whole game was 2.4 times as fast. It changes nothing in the simulation, which counts frames |
| Screen | 1920x1080 | Blackout's. The window takes the size of the desktop (`DisplayManager.java:37`). Sizes follow the height, the giant ship and its line the width; speeds and distances do not, so another screen is another game |
| Timers | count frames | They look like milliseconds but grow by 1000 per frame until they pass `System.nanoTime()`, in ms, which on Windows and Linux is about the time since the computer started |
| Clock at the start | on for 24 hours | Then the timers never wait. Within 7.5 minutes of starting the computer the giant ship could not fire on time |
| Seeds | one per run | The original takes a new seed from the clock for every rock, enemy and item. Here they come from the run's seed; the random numbers are Java's own formula |
| Keys | keyboard, held per frame | The gamepad, with its in-between speeds (`EntityPlayer.java:86-94`), pause and the French keys are left out |
| Numbers | 32-bit floats | As in the original. Far out they get coarse (steps of 2 pixels at x 16.7 million, about 4 hours) and that is kept, also in the browser |

## Speed

`pc.Speed`, JDK 17, frames per second of one game on one thread (60 is real time):

| | Free to use other cores for Java's own compiler | Everything held to one core |
|---|---|---|
| Random keys, from the start to death (about 9 s of play) | 388000 | 363000 |
| The same, reading all positions after every frame | 330000 | 243000 |
| Far into a run: 201 enemies, ultimate power, 6 minutes of play | 53000 | 25000 |

The bot's own thinking comes on top.

## What is tested

- **The same as the original program.** `test/original.sh` starts Blackout's own program: his `Init`, menu, main loop, window and drawing, with the real LWJGL
  and Slick from `legacy/libs`, on a virtual 1920x1080 screen. Only `Loader.java` is replaced (one unused method does not compile as
  decompiled), and keys, clock and seeds are ours. After **every frame** all positions to the last bit, hits, shields, power and score are compared.
  Three runs, 17000 frames, no difference: one with a death and a restart on R (5000), and two helped ones (6000 each) up to x 94464 with ultimate power, added
  waves and the giant ship firing. It draws in software at about 20 frames per second. What starts beyond that x, such as the power downs, was only checked by the rule tests.
- **The browser.** `browser/test/same.mjs` plays 30000 frames, up to x 228229, in Chromium 131: the same after every frame, 24466 frames per second. WebAssembly and not
  JavaScript, because TeaVM's JavaScript has no 32-bit floats. It needs WebAssembly GC and the final form of WebAssembly exceptions. Chromium 131 needs
  `--experimental-wasm-exnref` for the second; newer browsers should have it, which the watch page has to check.
- The helped runs get 7 shields before every frame, power 7 once and extra points, on both sides, to get to what only a very good player sees.
- **Not tested**: a real screen or graphics card, sound, the gamepad, Windows, Firefox, Safari, phones. The original was not run beyond the frames above. Nobody has
  compared the feeling of the game with Blackout's memory.
