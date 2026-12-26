package Entity;

import Game.Camera;
import Projectiles.Projectile;
import Projectiles.ProjectilesManager;
import java.util.List;
import java.util.function.IntPredicate;
import pc.DodgeBot;
import pc.ExtraGame;
import pc.Keys;

/** One check per rule of README.md, on the running game. Prints what it measured. */
public final class RulesTest {
    private static int checks;
    private static int failed;

    private static void check(String rule, Object expected, Object measured) {
        checks++;
        boolean same = expected.equals(measured);
        failed += same ? 0 : 1;
        java.lang.System.out.println((same ? "ok    " : "WRONG ") + rule + ": " + measured + (same ? "" : ", expected " + expected));
    }

    public static void main(String[] args) {
        if (args.length > 0) { // a seed: the long comparison, apart because it is slow
            fastIsTheSame(Long.parseLong(args[0]));
            end();
        }
        sameRun();
        random();
        start();
        flight();
        shooting();
        piercing();
        items();
        ultimatePowerAfterLosingGold();
        enemies();
        enemiesDoNotTouch();
        asteroidHit();
        walls();
        giantShipTouch();
        giantShipShots();
        giantShipAndShield();
        waves();
        normalGame();
        startPlaces();
        enemiesLate();
        bouncing();
        beamsAndRocks();
        end();
    }

    private static void end() {
        java.lang.System.out.println(checks + " checks, " + failed + " wrong");
        java.lang.System.exit(failed == 0 ? 0 : 1);
    }

    private static void random() {
        java.util.Random theirs = new java.util.Random(42);
        Random ours = new Random();
        ours.setSeed(42);
        boolean same = true;
        for (int i = 0; i < 1_000_000; i++) {
            int bound = i % 3 == 0 ? 1080 : i % 3 == 1 ? 50001 : 1 << (i % 30);
            same &= theirs.nextInt(bound) == ours.nextInt(bound);
        }
        check("the random numbers are those of java.util.Random", true, same);
    }

    /** Hash of a whole run, with everything a good player sees. */
    private static long run(long seed, int frames, boolean fast) {
        Peek.fast = fast;
        DodgeBot bot = new DodgeBot();
        ExtraGame.start(seed);
        long hash = 0;
        int keys = 0;
        for (int i = 0; i < frames; i++) {
            if (i % 5 == 0) {
                keys = bot.keys();
            }
            Peek.help(Peek.FULL_SHIELD | (i == 3000 ? Peek.FULL_POWER : 0) | (i % 2000 == 1999 ? Peek.MORE_SCORE : 0));
            ExtraGame.frame(i % 700 == 0 ? Keys.RESTART : keys);
            hash = hash * 31 + Peek.hash();
        }
        Peek.fast = true;
        return hash;
    }

    private static void sameRun() {
        check("the same seed and keys give the same run", true, run(3, 6000, true) == run(3, 6000, true));
        check("another seed gives another run", false, run(3, 600, true) == run(4, 600, true));
    }

    private static void fastIsTheSame(long seed) {
        check("seed " + seed + ": the changes for speed change nothing in 6000 frames", true, run(seed, 6000, true) == run(seed, 6000, false));
    }

    private static void start() {
        ExtraGame.start(1);
        check("start: shield, power", "1 2", EntityPlayer.shield + " " + EntityPlayer.up);
        int[] kinds = new int[18];
        for (List<Entity> list : List.of(EntityManager.asteroids, EntityManager.Enemy, EntityManager.Items)) {
            for (Entity e : list) {
                kinds[Peek.kind(e)]++;
            }
        }
        check("start: asteroids, power downs", "60 4", kinds[Peek.ASTEROID] + " " + kinds[Peek.POWER_DOWN]);
        check("start: machine guns, shotguns, snipers", "7 7 7", kinds[Peek.MACHINE_GUN] + " " + kinds[Peek.SHOTGUN] + " " + kinds[Peek.SNIPER]);
        check("start: power ups, shields, points, blue points", "2 2 2 2",
                kinds[Peek.POWER_UP] + " " + kinds[Peek.SHIELD] + " " + kinds[Peek.POINT] + " " + kinds[Peek.X_POINT]);
        check("start: gold and ultimate power, gold and ultimate shield", "1 1 1 1",
                kinds[Peek.GOLD_POWER] + " " + kinds[Peek.ULTIMATE_POWER] + " " + kinds[Peek.GOLD_SHIELD] + " " + kinds[Peek.ULTIMATE_SHIELD]);
        Entity giant = Peek.giantShip();
        check("sizes: ship, giant ship, item", "90.0 213.0x1080.0 180.0", Peek.player().w + " " + giant.w + "x" + giant.h + " " + EntityManager.Items.get(0).w);
    }

    /** Takes away everything but the two ships. */
    private static void empty() {
        EntityManager.asteroids.clear();
        EntityManager.Enemy.clear();
        EntityManager.Items.clear();
    }

    private static void quiet(long seed) {
        ExtraGame.start(seed);
        empty();
    }

    private static int framesUntil(int limit, int keys, IntPredicate done) {
        for (int i = 1; i <= limit; i++) {
            ExtraGame.frame(keys);
            if (done.test(i)) {
                return i;
            }
        }
        return -1;
    }

    /** Flies on as if the camera was here. */
    private static void at(float x) {
        Camera.scrollX = -x + EntityPlayer.xac;
    }

    private static void flight() {
        quiet(1);
        ExtraGame.frame(0);
        check("the ship starts in the middle of the screen", "915.0 495.0", EntityPlayer.xac + " " + EntityPlayer.yc);
        check("camera: first frame", -10.002f, Camera.scrollX);
        ExtraGame.frame(Keys.UP);
        ExtraGame.frame(Keys.RIGHT); // the ship is placed before the keys are read: x is seen one frame later, y at once
        check("a key moves the ship 10", "925.0 485.0", EntityPlayer.xac + " " + EntityPlayer.yc);
        ExtraGame.frame(Keys.DOWN | Keys.LEFT | Keys.SLOW);
        check("left shift: 5", "920.0 490.0", EntityPlayer.xac + " " + EntityPlayer.yc);
        framesUntil(300, Keys.UP | Keys.LEFT, i -> false);
        check("early on the ship stops at the edges, alive", "0.0 0.0 false", EntityPlayer.xac + " " + EntityPlayer.yc + " " + EntityPlayer.dead);
        framesUntil(300, Keys.DOWN | Keys.RIGHT, i -> false);
        check("the other two edges", "1830.0 990.0 false", EntityPlayer.xac + " " + EntityPlayer.yc + " " + EntityPlayer.dead);
        Camera.speed = 4499;
        ExtraGame.frame(0);
        ExtraGame.frame(0);
        float before = Camera.scrollX = -20000;
        ExtraGame.frame(0);
        check("camera: highest speed", 19f, before - Camera.scrollX);
    }

    private static void shooting() {
        int[] shots = {1, 2, 3, 5, 7, 9, 9, 18};
        for (int power = 0; power <= 7; power++) {
            quiet(1);
            EntityPlayer.up = power;
            ExtraGame.frame(Keys.FIRE);
            int count = ProjectilesManager.projectiles.size();
            int[] last = {0};
            int wait = framesUntil(100, Keys.FIRE, i -> {
                boolean fired = false;
                for (Projectile p : ProjectilesManager.projectiles) {
                    fired |= p.x == EntityPlayer.xc + 45;
                }
                return fired;
            });
            check("power " + power + ": shots, frames between them", shots[power] + " " + (9 + power), count + " " + wait);
        }
    }

    private static Entity firstOf(int kind) {
        for (List<Entity> list : List.of(EntityManager.asteroids, EntityManager.Enemy, EntityManager.Items)) {
            for (Entity e : list) {
                if (Peek.kind(e) == kind) {
                    return e;
                }
            }
        }
        throw new IllegalStateException();
    }

    /** Only this thing is left, at this place on the screen. */
    private static Entity only(int kind, float x, float y) {
        ExtraGame.start(1);
        ExtraGame.frame(0);
        Entity e = firstOf(kind);
        boolean item = EntityManager.Items.contains(e);
        boolean enemy = EntityManager.Enemy.contains(e);
        empty();
        (item ? EntityManager.Items : enemy ? EntityManager.Enemy : EntityManager.asteroids).add(e);
        e.x = x - Camera.scrollX;
        e.y = y;
        e.xa = 0;
        e.ya = 0;
        return e;
    }

    private static void piercing() {
        for (int power = 5; power <= 6; power++) {
            Entity rock = only(Peek.ASTEROID, 1500, 50);
            rock.hp = rock.initialHp = 1000;
            rock.w = 300;
            rock.h = 1000;
            EntityPlayer.up = power;
            ExtraGame.frame(Keys.FIRE);
            framesUntil(20, 0, i -> false);
            check("power " + power + (power == 5 ? ": each of 9 shots hits once, 1 point each" : ": the 9 shots go through and hit in every frame, more points"),
                    true, power == 5 ? EntityPlayer.score == 9 && rock.hp == 991 : EntityPlayer.score > 27 && rock.hp == 1000 - EntityPlayer.score);
        }
        Entity rock = only(Peek.ASTEROID, 1500, 495);
        rock.hp = rock.initialHp = 1;
        EntityPlayer.up = 0;
        float before = rock.x;
        framesUntil(30, Keys.FIRE, i -> EntityPlayer.score > 0);
        check("a shot rock comes back 2850 to 7500 further", true, rock.x - before >= 2850 && rock.x - before <= 7500);
    }

    private static String take(int kind, int power, int shield) {
        only(kind, 900, 450);
        EntityPlayer.up = power;
        EntityPlayer.shield = shield;
        ExtraGame.frame(0);
        return EntityPlayer.up + " " + EntityPlayer.shield + " " + EntityPlayer.score;
    }

    private static void items() {
        check("power up at 2, 4, 5, 6", "3 1 0, 5 1 0, 5 1 0, 6 1 0",
                take(Peek.POWER_UP, 2, 1) + ", " + take(Peek.POWER_UP, 4, 1) + ", " + take(Peek.POWER_UP, 5, 1) + ", " + take(Peek.POWER_UP, 6, 1));
        check("gold power at 0, 7", "6 1 0, 7 1 0", take(Peek.GOLD_POWER, 0, 1) + ", " + take(Peek.GOLD_POWER, 7, 1));
        check("ultimate power at 5, 6", "5 1 0, 7 1 0", take(Peek.ULTIMATE_POWER, 5, 1) + ", " + take(Peek.ULTIMATE_POWER, 6, 1));
        check("power down at 7, 6, 0", "6 1 0, 5 1 0, 0 1 0",
                take(Peek.POWER_DOWN, 7, 1) + ", " + take(Peek.POWER_DOWN, 6, 1) + ", " + take(Peek.POWER_DOWN, 0, 1));
        check("shield at 0, 3, 5", "2 1 0, 2 3 0, 2 5 0", take(Peek.SHIELD, 2, 0) + ", " + take(Peek.SHIELD, 2, 3) + ", " + take(Peek.SHIELD, 2, 5));
        check("gold shield at 0, 5, 6", "2 5 0, 2 5 0, 2 6 0",
                take(Peek.GOLD_SHIELD, 2, 0) + ", " + take(Peek.GOLD_SHIELD, 2, 5) + ", " + take(Peek.GOLD_SHIELD, 2, 6));
        check("ultimate shield", "2 7 0", take(Peek.ULTIMATE_SHIELD, 2, 0));
        check("point, blue point", "2 1 10, 2 1 100", take(Peek.POINT, 2, 1) + ", " + take(Peek.X_POINT, 2, 1));
        // The whole 90 pixels of the ship count for items.
        only(Peek.POINT, 1004, 495);
        ExtraGame.frame(0);
        int near = EntityPlayer.score;
        only(Peek.POINT, 1025, 495);
        ExtraGame.frame(0);
        check("an item touches the edge of the ship; not beyond", "10 0", near + " " + EntityPlayer.score);
    }

    private static void ultimatePowerAfterLosingGold() {
        only(Peek.GOLD_POWER, 900, 450);
        ExtraGame.frame(0);
        EntityPlayer.up = 2; // after four power downs
        EntityManager.Items.clear();
        Entity other = new UltimatePower(null, 0, 0, 180, 180, false, 0, 0, 0, 0, false, 0, 0);
        other.x = 900 - Camera.scrollX;
        other.y = 450;
        other.texture = Peek.player().texture;
        EntityManager.Items.add(other);
        ExtraGame.frame(0);
        check("bug: after gold was had once, ultimate power also works at power 2", 7, EntityPlayer.up);
    }

    private static String cadence(int kind) {
        Entity enemy = only(kind, 1700, 300);
        StringBuilder frames = new StringBuilder();
        int shots = 0;
        int first = -1;
        int second = -1;
        int perFrame = 0;
        int inFirst = 0;
        boolean pause = true;
        for (int i = 0; i < 400; i++) {
            ProjectilesManager.Eprojectiles.clear();
            ExtraGame.frame(0);
            int now = ProjectilesManager.Eprojectiles.size();
            if (now > 0) {
                perFrame = now;
                if (pause) {
                    if (first < 0) {
                        first = i;
                    } else if (second < 0) {
                        second = i;
                    }
                }
                inFirst += second < 0 ? now : 0;
            }
            pause = now == 0;
        }
        return perFrame + " at once, " + inFirst + " per burst, every " + (second - first) + " frames";
    }

    private static void enemies() {
        check("machine gun", "1 at once, 1 per burst, every 11 frames", cadence(Peek.MACHINE_GUN));
        check("shotgun", "5 at once, 5 per burst, every 101 frames", cadence(Peek.SHOTGUN));
        check("sniper", "1 at once, 21 per burst, every 71 frames", cadence(Peek.SNIPER));
        for (int kind = Peek.MACHINE_GUN; kind <= Peek.SNIPER; kind++) {
            Entity e = only(kind, 1700, 300);
            ExtraGame.frame(0);
            float y = e.y;
            ExtraGame.frame(0);
            check("enemy " + kind + ": hits it takes, x on the screen, pixels up or down per frame", "5 1830 " + (kind == Peek.MACHINE_GUN ? 10 : kind == Peek.SHOTGUN ? 3 : 5),
                    e.hp + " " + Math.round(e.x + Camera.scrollX) + " " + Math.round(e.y - y));
        }
        Entity e = only(Peek.MACHINE_GUN, 1700, 300);
        e.hp = 1;
        EntityPlayer.up = 5;
        e.y = 495;
        float before = e.x;
        for (int i = 0; i < 200 && EntityPlayer.score == 0; i++) {
            e.y = 495;
            before = e.x;
            EntityPlayer.shield = 7;
            ExtraGame.frame(Keys.FIRE);
        }
        check("a shot enemy comes back 50000 to 100000 further below 2000 points", true, e.x - before >= 49900 && e.x - before <= 100100);
    }

    private static void enemiesDoNotTouch() {
        Entity e = only(Peek.SHOTGUN, 1830, 495);
        framesUntil(100, Keys.RIGHT, i -> false);
        ProjectilesManager.Eprojectiles.clear();
        EntityPlayer.shield = 0;
        e.y = 495;
        ExtraGame.frame(Keys.RIGHT);
        check("flying into an enemy does nothing", "true false", (EntityPlayer.xc + 90 > e.x) + " " + EntityPlayer.dead);
    }

    private static void asteroidHit() {
        only(Peek.ASTEROID, 930, 520);
        ExtraGame.frame(0);
        check("a rock takes one shield and no power", "0 2 false", EntityPlayer.shield + " " + EntityPlayer.up + " " + EntityPlayer.dead);
        only(Peek.ASTEROID, 930, 520);
        EntityPlayer.shield = 0;
        ExtraGame.frame(0);
        check("without a shield it kills", true, EntityPlayer.dead);
        // Only the middle 45 pixels of the ship can be hit. The camera moves 10 before the rock looks.
        Entity rock = only(Peek.ASTEROID, 0, 520);
        rock.x = EntityPlayer.xc + 68;
        ExtraGame.frame(0);
        int beside = EntityPlayer.shield;
        rock = only(Peek.ASTEROID, 0, 520);
        rock.x = EntityPlayer.xc + 67;
        ExtraGame.frame(0);
        check("a rock 68 from the left side of the ship misses, 67 hits", "1 0", beside + " " + EntityPlayer.shield);
    }

    private static void walls() {
        for (int key : new int[] {Keys.UP, Keys.DOWN}) {
            quiet(1);
            ExtraGame.frame(0);
            at(50000);
            Entity ship = Peek.player();
            EntityPlayer.shield = 7;
            framesUntil(200, key, i -> EntityPlayer.dead || ship.x > 50980);
            check("up to x 51000 the edge does nothing, y " + ship.y, false, EntityPlayer.dead);
            framesUntil(5, key, i -> EntityPlayer.dead);
            check("after that it kills at once, also with 7 shields", "true 7 true", EntityPlayer.dead + " " + EntityPlayer.shield + " " + (ship.x > 51000));
            quiet(1);
            ExtraGame.frame(0);
            at(52000);
            Entity again = Peek.player();
            framesUntil(100, key, i -> EntityPlayer.dead);
            check("the line: y", key == Keys.UP ? 45f : 945f, again.y); // in steps of 10 from 495: 54 is the first allowed, 936 the last
        }
    }

    private static void giantShipTouch() {
        quiet(1);
        ExtraGame.frame(0);
        at(50000);
        framesUntil(200, 0, i -> Peek.player().x > 51000);
        framesUntil(2000, Keys.LEFT, i -> EntityPlayer.dead);
        check("flying back kills at screen x (the line is 96, the front of the giant ship 213)", "true 95.0", EntityPlayer.dead + " " + (Peek.player().x - (int) -Camera.scrollX));
        quiet(1);
        ExtraGame.frame(0);
        at(40000);
        framesUntil(200, Keys.LEFT, i -> false);
        check("before x 51000 the left edge is safe", "0.0 false", EntityPlayer.xac + " " + EntityPlayer.dead);
        quiet(1);
        ExtraGame.frame(0);
        at(50001);
        ExtraGame.frame(0);
        int slides = framesUntil(400, 0, i -> Peek.giantShip().x + Camera.scrollX >= -0.01f);
        check("the giant ship slides in, frames", 213, slides);
        for (int i = 0; i < 20; i++) {
            Peek.giantShip().hp = 1;
            ExtraGame.frame(Keys.FIRE);
        }
        check("it is always there", true, EntityManager.entities.get(0) instanceof BackShip);
    }

    private static void giantShipShots() {
        quiet(1);
        ExtraGame.frame(0);
        at(50501);
        ExtraGame.frame(0); // the giant ship sees the place of the frame before
        StringBuilder bursts = new StringBuilder();
        int since = 0;
        int length = 0;
        for (int i = 1; i <= 1000; i++) {
            ProjectilesManager.BSprojectiles.clear();
            ExtraGame.frame(0);
            int now = ProjectilesManager.BSprojectiles.size();
            if (now > 0 && length++ == 0) {
                bursts.append(i - since).append(" ");
                since = i;
            }
            if (now == 0 && length > 0) {
                bursts.append("(").append(length).append(" long) ");
                length = 0;
            }
        }
        check("giant ship: frames to the first burst, then between bursts", "434 (18 long) 251 (18 long) 251 (18 long) ", bursts.toString());

        // It aims at where the player was when the aim is locked: 67 frames before the first beam.
        quiet(1);
        ExtraGame.frame(0);
        at(50501);
        ExtraGame.frame(0);
        int aimed = framesUntil(1000, 0, i -> BackShip.aim);
        int locked = framesUntil(1000, 0, i -> BackShip.lock);
        int fires = framesUntil(1000, 0, i -> !ProjectilesManager.BSprojectiles.isEmpty());
        check("aim after, lock after, fire after", "267 100 67", aimed + " " + locked + " " + fires);
    }

    private static void giantShipAndShield() {
        for (int shield : new int[] {0, 1, 3, 5, 7}) {
            quiet(1);
            ExtraGame.frame(0);
            at(50501);
            framesUntil(1000, 0, i -> !ProjectilesManager.BSprojectiles.isEmpty());
            EntityPlayer.shield = shield;
            int[] first = {0};
            int last = framesUntil(100, 0, i -> {
                if (first[0] == 0 && EntityPlayer.shield < shield) {
                    first[0] = i;
                }
                return EntityPlayer.dead;
            });
            java.lang.System.out.println("      staying on the aimed spot with " + shield + " shields: first hit in frame " + (first[0] == 0 ? last : first[0]) + ", dead in frame " + last);
            check("giant ship: " + shield + " shields do not save a player who stays", true, last > 0);
        }
        quiet(1);
        ExtraGame.frame(0);
        at(50501);
        framesUntil(1000, 0, i -> BackShip.lock);
        framesUntil(110, Keys.UP, i -> Peek.player().y < 250);
        framesUntil(100, 0, i -> false);
        check("a player who flies away after the lock is not hit", "1 false", EntityPlayer.shield + " " + EntityPlayer.dead);
    }

    private static void waves() {
        ExtraGame.start(1);
        int before = EntityManager.Enemy.size();
        EntityPlayer.score = 1000;
        ExtraGame.frame(0);
        int at1000 = EntityManager.Enemy.size();
        EntityPlayer.score = 1001;
        ExtraGame.frame(0);
        check("enemies at the start, at 1000 and at 1001 points", "21 21 27", before + " " + at1000 + " " + EntityManager.Enemy.size());
        EntityPlayer.score = 3500;
        framesUntil(5, 0, i -> false);
        check("at 3500 points", 21 + 3 * 6, EntityManager.Enemy.size());
        EntityPlayer.dead = true;
        ExtraGame.frame(0);
        ExtraGame.frame(Keys.RESTART);
        EntityPlayer.score = 3500;
        framesUntil(5, 0, i -> false);
        check("bug: after a restart with R the waves already had do not come again", 21, EntityManager.Enemy.size());
        ExtraGame.start(1);
        EntityPlayer.score = 3500;
        framesUntil(5, 0, i -> false);
        check("a newly opened game has them all", 39, EntityManager.Enemy.size());
    }

    /** The other difficulty, only to compare. */
    private static void normalGame() {
        ExtraGame.start(1);
        EntityManager.StartGame();
        int snipers = 0;
        for (Entity e : EntityManager.Enemy) {
            snipers += Peek.kind(e) == Peek.SNIPER ? 1 : 0;
        }
        check("normal: enemies, snipers, shield, power", "20 0 0 0", EntityManager.Enemy.size() + " " + snipers + " " + EntityPlayer.shield + " " + EntityPlayer.up);
        empty();
        ExtraGame.frame(0);
        at(101001);
        ExtraGame.frame(0);
        int bursts = 0;
        int first = 0;
        boolean firing = false;
        for (int i = 1; i <= 1501; i++) {
            ProjectilesManager.BSprojectiles.clear();
            EntityPlayer.shield = 7;
            ExtraGame.frame(i % 40 < 20 ? Keys.UP : Keys.DOWN);
            boolean now = !ProjectilesManager.BSprojectiles.isEmpty();
            if (now && !firing) {
                bursts++;
                first = first == 0 ? i : first;
            }
            firing = now;
        }
        check("normal: giant ship, first burst, bursts in one round of 1501 frames", "1231 7", first + " " + bursts);
        framesUntil(100, Keys.UP, i -> false);
        check("normal: the top edge does nothing", "0.0 false", EntityPlayer.yc + " " + EntityPlayer.dead);
        framesUntil(300, Keys.LEFT, i -> EntityPlayer.dead);
        check("normal: flying into the giant ship kills too, from x 102000 on", "true true", EntityPlayer.dead + " " + (Peek.player().x > 102000));
    }

    private static void startPlaces() {
        float[] low = new float[18];
        float[] high = new float[18];
        java.util.Arrays.fill(low, Float.MAX_VALUE);
        for (int seed = 0; seed < 3000; seed++) {
            ExtraGame.start(seed);
            for (List<Entity> list : List.of(EntityManager.asteroids, EntityManager.Enemy, EntityManager.Items)) {
                for (Entity e : list) {
                    int kind = Peek.kind(e);
                    low[kind] = Math.min(low[kind], e.x);
                    high[kind] = Math.max(high[kind], e.x);
                }
            }
        }
        int[][] places = {{Peek.ASTEROID, 2850, 7500}, {Peek.MACHINE_GUN, 25000, 100000}, {Peek.SHOTGUN, 25000, 100000}, {Peek.SNIPER, 25000, 100000},
            {Peek.POWER_UP, 20000, 20000}, {Peek.GOLD_POWER, 75000, 100000}, {Peek.ULTIMATE_POWER, 225000, 300000}, {Peek.SHIELD, 10000, 10000},
            {Peek.GOLD_SHIELD, 50000, 75000}, {Peek.ULTIMATE_SHIELD, 100000, 150000}, {Peek.POINT, 2850, 7500}, {Peek.X_POINT, 28500, 75000},
            {Peek.POWER_DOWN, 100000, 150000}};
        for (int[] p : places) {
            float near = (p[2] - p[1]) / 100f;
            check("first place of kind " + p[0] + ", " + p[1] + " to " + p[2] + ", over 3000 seeds", true,
                    low[p[0]] >= p[1] && low[p[0]] <= p[1] + near && high[p[0]] <= p[2] && high[p[0]] >= p[2] - near);
        }
    }

    private static void enemiesLate() {
        ExtraGame.start(1);
        ExtraGame.frame(0);
        empty();
        at(200000);
        EntityPlayer.score = 1001;
        ExtraGame.frame(0);
        int atEdge = 0;
        for (Entity e : EntityManager.Enemy) {
            atEdge += Math.abs(e.x + Camera.scrollX - 1830) < 1 ? 1 : 0;
        }
        check("bug: far into a run all 6 new enemies are at the right edge at once", 6, atEdge);
        Entity e = only(Peek.SHOTGUN, 1700, 495);
        EntityPlayer.score = 2000;
        e.hp = 1;
        float before = e.x;
        for (int i = 0; i < 60 && e.hp == 1; i++) {
            e.y = 495;
            before = e.x;
            ExtraGame.frame(Keys.FIRE);
        }
        check("from 2000 points on a shot enemy comes back 10000 to 20000 further", true, e.x - before >= 9900 && e.x - before <= 20100);
    }

    private static void bouncing() {
        for (int power = 6; power <= 7; power++) {
            quiet(1);
            ExtraGame.frame(0);
            EntityPlayer.up = power;
            Peek.player().y = 20;
            ExtraGame.frame(Keys.FIRE);
            boolean turned = false;
            for (int i = 0; i < 12; i++) {
                ExtraGame.frame(0);
                for (Projectile p : ProjectilesManager.projectiles) {
                    turned |= p.direction.y > 0 && p.rotation > 0 && p.y < 0 || p.y < -80;
                }
            }
            check("power " + power + ": shots bounce off the top", power == 7, turned);
        }
    }

    private static void beamsAndRocks() {
        Entity rock = only(Peek.ASTEROID, 550, 440);
        at(50501);
        float[] place = {0};
        for (int i = 0; i < 460; i++) {
            rock.hp = 1;
            rock.x = 550 - Camera.scrollX;
            place[0] = rock.x;
            ExtraGame.frame(i > 380 && i < 405 ? Keys.UP : 0); // out of the way, not up to the edge
            if (rock.x - place[0] > 2000) {
                break;
            }
        }
        check("a beam destroys a rock, no points", "true 0", (rock.x - place[0] > 2000) + " " + EntityPlayer.score);
    }
}
