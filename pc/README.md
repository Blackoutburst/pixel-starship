# The old PC game, Extra difficulty, without a window

Blackout's PC game from `../legacy`, as a simulation for training a bot and, later, for a page to watch it. **The rules are the legacy
files themselves**: `build.sh` compiles them as they are, against small stand-ins for the window, the sound and the libraries. There is no second copy
of any rule, and the browser version is made from the same compiled classes.

Extra is complete in the legacy source: the menu entry, start, rules and pictures are all there. The version text is "1.0 Pre 2" (`Game/Update.java:109`).
Whether a later version ever existed cannot be seen from the files.

```
./build.sh                                            # JDK 17 only, a few seconds -> target/classes
java -XX:+UseSerialGC -cp target/classes pc.Speed 5   # frames per second
./test.sh                                             # rules, the measurements below, repeatable runs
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
| Upgrades come during the run and can be lost; losing the piercing shot is almost a game over | **Confirmed, except "almost a game over", which the code cannot say.** Only the red power down takes power, one level (`PowerDown.java:25`). Hits never do. Piercing is power 6 and 7 (`Asteroid.java:34`). From 6 you fall to 5, and **a normal power up cannot bring you back** (`PowerUp.java:25` stops at 5): only the gold one can (`GoldPower.java:25`), and after it was taken the next is 75000 to 100000 pixels away, 66 to 88 s. His levels are one higher than the code's, see [Items](#items) |
| A giant ship at the back in both difficulties, cannot be killed, backing into it kills | **Confirmed.** It has no hits to lose and no code compares it with shots. The line is not its front (213 pixels) but **screen x 96**, inside it (`EntityPlayer.java:110`, `:128`). It slides in from x 50000, in 213 frames (normal: 100000), and kills from x 51000 (normal: 102000). Before that the left edge is safe |
| On Extra you may not touch the top or bottom | **Confirmed, but only from x 51000 on**, about 1 minute into the run (`EntityPlayer.java:114-121`). Then y above 54 or below 1026 kills at once, whatever the shield. Before that the edges only stop you |
| On Extra more enemies fire at you | **Confirmed.** 21 enemies instead of 20 at the start, but from x 25000 instead of 50000; the sniper only exists on Extra; 6 more per 1000 points from 1001 instead of 2 per 1000 from 2001. Machine gun and shotgun also fire about twice as often, with faster bullets |
| On Extra the giant ship shoots much more often, and any hit kills at once, ignoring the shield | **More often: confirmed.** It takes aim every 251 frames (4.2 s) instead of every 1501 (25 s). Normal then fires 7 bursts at the same spot, Extra 1. **Ignoring the shield: corrected.** A beam takes one shield per frame and beam, and is not used up (`BackShipProjectiles.java:32-40`). So with a shield the first touch does not kill, but **a ship that stands still in the beams always dies, with any shield, within 9 frames** (0.15 s). Only a ship that flies out of them can live. See [The giant ship's hit](#the-giant-ships-hit). It is the same on normal |

## Every rule of Extra

Lines are in `../legacy/Entity` unless a folder is given. Distances in pixels at 1920x1080. "x" is the distance flown (the ship's place in the world). A check in
`test/java/Entity` measures each row marked T on the running game.

| Rule | Where | |
|---|---|---|
| Start: 1 shield, power 2, ship in the middle at 915, 495 | `EntityManager.java:186`, `EntityPlayer.java:47` | T |
| Speed of flight: 10 per frame, +0.002 every frame, at most 19 after 4500 frames | `Game/Camera.java:22-25` | T |
| The ship moves 10 per frame, 5 with left shift; diagonal is not slower | `EntityPlayer.java:68-85` | T |
| Edges and the giant ship's line: see above | `EntityPlayer.java:95-122` | T |
| Ship 90x90. Rocks and shots only hit its middle 45x45; items count for all 90. Rocks, power downs, bullets and beams are moved before the ship, so they meet its place of the frame before (10 to 19 pixels less far) | `Asteroid.java:87`, `Projectiles/Bullet.java:32`, `Point.java:21`, `EntityManager.java:294-316` | T |
| Firing: held or pressed, one salvo every 9 + power frames, so **more power fires more slowly** (bug, kept) | `EntityPlayer.java:132-157` | T |
| Shots per salvo at power 0 to 7: 1, 2, 3, 5, 7, 9, 9, 18. At most 15 degrees up or down, at power 7 from 40 down to 45 up | `EntityPlayer.java:305-374` | T |
| Shots fly 60 per frame, 70 at power 7; on the screen that is 41 and 51 at full flight speed. Gone at the right edge. At power 7 they bounce off top and bottom. The power of this moment counts, also for shots already flying | `Projectiles/Lazer.java:18-48` | T (speed, bouncing) |
| A shot takes 1 hit and gives 1 point. From power 6 on it goes on and hits again in every frame it touches, a point each time | `Asteroid.java:31-50`, `SniperEnemy.java:55-82` | T |
| 60 rocks: 60 to 108 big, 1 to 5 hits, drift -1 to 1 in both directions. Shot, missed or hit by the ship: back 2850 to 7500 further | `EntityManager.java:219-227`, `Asteroid.java:22-124` | T |
| A rock or bullet costs 1 shield; without a shield it kills | `Asteroid.java:88-101`, `Projectiles/Bullet.java:33-42` | T |
| Enemies: 90x90, 5 hits; 7 of each kind start at x 25000 to 100000. They stop at the right edge and stay until shot or hit by the giant ship | `EntityManager.java:228-238`, `SniperEnemy.java:111-135` | T |
| Enemies only fire at the right edge, and **flying into one does nothing** | the same files: there is no such check | T |
| Enemies that were destroyed come back 50000 to 100000 further, from 2000 points on 10000 to 20000. The points before that frame count | `SniperEnemy.java:49-54`, `:71` | T |
| Machine gun: 10 up or down per frame, a bullet every 11 frames, level, 25 per frame on the screen at full flight speed | `MachineGunEnemy.java:32`, `:135-139` | T |
| Shotgun: 3 per frame, 5 bullets every 101 frames, 21 to 23 per frame to the left and 7 up to 5 down | `ShotGunEnemy.java:35`, `:135-144` | T |
| Sniper: 5 per frame, 21 bullets in a row, one per frame, every 71 frames. See [The snipers](#the-snipers) | `SniperEnemy.java:35`, `:138-145` | T |
| The timers of all three run on the way to the screen too, so **each fires in the frame it reaches the edge**: one bullet, or the 5 of the shotgun | `SniperEnemy.java:46`, `MachineGunEnemy.java:43`, `ShotGunEnemy.java:31` | T |
| 2 machine guns, 2 shotguns, 2 snipers more at 1001 points and every 1000 after, 50000 to 100000 from the start of the world, **not from the ship** (bug, kept): late in a run they are all at the right edge at once | `EntityManager.java:255-268` | T |
| Giant ship: counts from x 50500. Aims after 267 frames, the spot is fixed after 367, fires 4 beams per frame in frames 434 to 451. Then every 251 frames | `BackShip.java:40-122` | T |
| It aims at the last place before the spot is fixed. 67 frames remain until the first beam, 69 to about 120 until the first touch | `BackShip.java:47`, `EntityPlayer.java:514-521` | T |
| Beams move about 50 per frame, also destroy rocks and enemies (no points), and are not used up. They hit with 50x10, their picture is 300x50 | `Projectiles/BackShipProjectiles.java:20-40`, `:57`, `Asteroid.java:71` | T (not the picture) |
| Items | see [Items](#items) | T |
| Time alone gives no points | `score` is only changed in the lines above | |
| After death the world runs on, so **shots still flying can add points** (kept; `frame` returns false at the death, the score then is the score of the run) | `Asteroid.java:33` | |

### The giant ship's hit

`test/java/Entity/GiantShipTest.java`: 36968 bursts, with the ship on a grid or at random places, each burst that touches played again with every shield from 0 to 7.

- Four beams per frame for 18 frames (`BackShip.java:94-111`), each 50x10. In every frame each beam on the ship's middle takes a shield; without one it kills.
- **Bug, kept: the beams start 188 pixels too far left.** They are aimed from x 188, but their own count of x starts at 0 (`BackShipProjectiles.java:12`, `:20-22`).
  They meet 188 pixels left of the spot and pass the spot itself too high or too low, unless they fly nearly level. (An earlier version of this file said they meet at the spot. That was wrong.)

| The ship | touched | frames with a hit | shields the whole burst would take | alive after a touch with 0, 1, 3, 5, 7 shields |
|---|---|---|---|---|
| stays on the aimed spot, 3956 places | 79 %: ship at x up to 499 30 %, 500 to 999 87 %, from 1000 on 100 % | 18 to 20 | 18 to 108, half of them up to 36 | never |
| stays, the spot is somewhere else | 20 % | 18 to 32 | 18 to 144 | never |
| flies through, 10 per frame, 8 directions | 32 % | 1 to 31 | 1 to 137, half of them up to 16 | 0, 3, 8, 13, 19 % |
| flies through with left shift, 5 per frame | 29 % | 1 to 31 | 1 to 153, half of them up to 18 | 0, 3, 9, 14, 20 % |

So a ship that stays and is touched loses 15 shields or more, and 7 is the most there is. It dies in the frame of the first touch without a shield, and with 7 shields 2 to 9 frames
after it (middle 5). **A ship survives exactly when the burst takes no more shields than it has**, and that only happens when it flies out of the beam, or only brushes it in flight.
Leaving the spot straight up or down: started 40 frames after the lock 4 % are still touched, after 60 frames 11 %, after 70 20 %, after 80 43 %.

### The snipers

`test/java/Entity/SniperTest.java`. Numbers for a flight speed of 19 per frame, in brackets for 14 (about x 25000, where the first can come).

- **Aim:** each bullet at the middle of the ship, where it is in that frame; not ahead of it (`SniperEnemy.java:139`).
- **Way:** the bullet goes 9 times its direction sideways and 21 times up or down (`SniperEnemy.java:141`, `Projectiles/Bullet.java:18-19`), but the flight pulls it left by another
  19 per frame. So **it falls short: it never gets as far up or down as the ship is** (0 of 21308 misses went too far). An earlier version of this file said a sniper only hits
  when you are level with it. That was wrong:

| Ship higher or lower by | 0 to 99 | 100 to 199 | 200 to 299 | 300 and more |
|---|---|---|---|---|
| bullets that hit a ship that stays | 99 % (100) | 39 % (97) | 0 % (67) | 0 % (10) |
| a ship that flies up all the time | 0 % (0) | 3 % (2) | 4 % (3) | 4 % (3) |

- **Damage:** a bullet costs one shield and is gone; without a shield it kills (`Bullet.java:33-42`). The 21 bullets of a burst count one by one: a ship that stays is not hit at all
  in 64 % of the places, but up to 21 times in others, 5.8 on average.
- **Timing:** one bullet when it reaches the edge, 51 frames later the first 21, then 21 every 71 frames (50 frames without). Between y -5 and 995, 5 per frame.
- **How often:** 7 from the start, evenly over x 25000 to 100000: 2.4 of them up to x 50000. 2 more with every wave. 5 hits, 5 points, back as every enemy. Never on normal.

### Items

The power on the screen is the number of the code: 0 to 5, then "Gold" (6) and "Ultimate" (7) (`Game/Update.java:85-93`). **Blackout counts one more**: his 6, 7 and 8 are 5, 6 and 7 here.
`test/java/Entity/ItemTest.java` measures each item at every power, each hitbox at 2000 places, and each picture.

| Item | What it does | Line | Where and when again |
|---|---|---|---|
| Power up | power +1 up to 5; nothing at 5, 6, 7 | `PowerUp.java:25` | two, both at x 20000; 20000 after taken; missed: 2850 to 7500 |
| Gold power | power 6 from any level below; nothing at 7. Piercing | `GoldPower.java:25` | 75000 to 100000, the same after taken; missed: 7500 to 10000 |
| Ultimate power | power 7, piercing and bouncing. **Only from 6 on, or once gold was taken in this run.** Otherwise it is black and cannot be taken | `UltimatePower.java:21-26`, `:89-94` | 225000 to 300000, 300000 to 400000 after taken; missed: 15000 to 20000 |
| Power down (red) | power -1, not below 0. From 7 to 6: no more bouncing. From 6 to 5: no more piercing | `PowerDown.java:25` | four, 100000 to 150000; 20000 after taken or missed |
| Shield | shield +1 up to 3 | `Shield.java:25` | two, both at x 10000; 10000 after taken; missed: 2850 to 7500 |
| Gold shield | 5 shields, not with 6 or 7 | `GoldShield.java:25` | 50000 to 75000, the same after taken; missed: 7500 to 10000 |
| Ultimate shield | 7 shields | `UltimateShield.java:25` | 100000 to 150000, the same after taken; missed: 15000 to 20000 |
| Point, blue point | 10 and 100 points | `Point.java:25`, `XPoint.java:25` | two each. Point: 2850 to 7500; 5000 after taken; missed: 2850 to 7500. Blue: 28500 to 75000; 30000 after taken or missed |

The first places are in `EntityManager.java:190-218`, "taken" and "missed" are the `this.x +=` lines of each file.

- **Hitbox: 180x180 for all nine** (`Display.getHeight() / 18 * 3` in the same lines), against the whole 90x90 of the ship (line 21 of each file). **Drawn 180x180 too** (`QuadM` in `render()`:
  line 97, `UltimatePower.java:90`, `PowerDown.java:88`, `UltimateShield.java:89`, `Point.java:87`, `XPoint.java:87`), **but what can be seen is only 73x79 (the four powers) or 79x79 (the others) in the
  middle**, from 51,51 on: the rest of the picture is empty. So an item is taken when the ship is still about 50 pixels away from what you see, and a red one too.
- After the first, an item gets a y from 0 to 1029 and can hang out at the bottom. From y 1026 on it cannot be taken where the edge kills.
- **What Blackout remembers:** regular +1 up to 6: confirmed (5 here). Gold straight to 7 with piercing: confirmed (6). Red -1, from gold down to 6 without piercing: confirmed (5).
  Ultimate 8 with piercing and bouncing: confirmed (7). **From any level: only after gold was taken once in the run** (a bug, kept: the power of the unused computer player stays at 6, `UltimatePower.java:21`,
  `GoldPower.java:28`). About every 20000 frames: confirmed, 15789 to 21053 after taken at full speed; the first earlier, 12854 to 16803 frames after the start (without a pause, ship in the middle).

### The two warnings

`EntityPlayer.java:228-255` and `:378-420`; "x" is the ship's own place, the frames are for a ship in the middle of the screen. Measured in `ItemTest.java`.

| x | frame | |
|---|---|---|
| 22500 | 1826 | **Yellow** warning, faded away at frame 1945 (2 s) |
| from 25000 | from about 2006 | The enemies' places begin (`EntityManager.java:228-238`): 28479 for the nearest on average. An enemy is seen about 1000 pixels before the ship gets there |
| 50000 | 3608 | **Red** warning, faded away at frame 3713. One frame later the giant ship starts to slide in (all of it after 213 frames) and **the edge lasers are drawn** (`BackShip.java:123`, `:227-233`) |
| 51000 | 3666 | Only now the edges kill, and the giant ship's line: 1 s after the red warning (`EntityPlayer.java:105-120`) |
| 50500 | | The giant ship's timer starts. It aims at frame 3904, 5 s after the warning, and fires at 4071, 7.7 s after it |

**Blackout is right about all three**: yellow means that enemies can appear, red that the giant ship arrives, and the edge lasers appear with the red warning. They only are harmless for the first second.
On normal: yellow at 45000 (enemies from 50000), red at 100000, no edge lasers.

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
  Four runs, 21400 frames, no difference: one with a death and a restart on R (5000), two helped ones (6000 each) up to x 94464 with ultimate power, added
  waves and the giant ship firing, and one that stands still (4400): on the left, where the first burst misses its own spot, then in the middle, where the second hits. It draws in software at 5 to 20 frames per second, by how busy the computer is. What starts beyond that x, such as the power downs, was only checked by the rule tests.
- **On a busy computer** the comparison takes longer, but nothing else changes: it counts frames, not time. The limits only end a program that hangs: 180 s without a new frame, also at the
  start (`STALL`), 2 hours in all (`LIMIT`), 5 minutes for the browser to start. A wrong frame, a window that does not open and a failed part each end `test.sh` with an error.
- **The browser.** `browser/test/same.mjs` plays 30000 frames, up to x 228229, in Chromium 131: the same after every frame, 24466 frames per second. WebAssembly and not
  JavaScript, because TeaVM's JavaScript has no 32-bit floats. It needs WebAssembly GC and the final form of WebAssembly exceptions. Chromium 131 needs
  `--experimental-wasm-exnref` for the second; newer browsers should have it, which the watch page has to check.
- The helped runs get 7 shields before every frame, power 7 once and extra points, on both sides, to get to what only a very good player sees.
- **Not tested**: a real screen or graphics card, sound, the gamepad, Windows, Firefox, Safari, phones. The original was not run beyond the frames above. Nobody has
  compared the feeling of the game with Blackout's memory.
