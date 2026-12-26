package Entity;

import Game.Camera;
import Projectiles.Projectile;
import Projectiles.ProjectilesManager;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import pc.ExtraGame;
import pc.Keys;

/**
 * What a hit of the giant ship costs: from every place, with 0 to 7 shields, standing still and flying. Prints what it measured; README.md has the
 * same numbers. Two parts: without an argument the ship stands still, with one it flies.
 */
public final class GiantShipTest {
    /** Frames looked at after the aim is locked: 67 until the first beam, 18 with new beams, and the longest way over the screen. */
    private static final int AFTER_LOCK = 170;
    private static final int[] DIRECTIONS = {Keys.UP, Keys.DOWN, Keys.LEFT, Keys.RIGHT, Keys.UP | Keys.LEFT, Keys.UP | Keys.RIGHT, Keys.DOWN | Keys.LEFT,
        Keys.DOWN | Keys.RIGHT};
    private static final int LEFT = 97;
    private static final int RIGHT = 1830;
    private static final int TOP = 54;
    private static final int BOTTOM = 936;

    private static Field shipX;
    private static Field timer;
    /** 4500: 19 per frame, the most. The first burst of a run comes at about 4100. */
    private static float speed = 4500;
    private static final java.util.Random random = new java.util.Random(9);

    // What one burst did to a ship.
    private static final int[] hits = new int[AFTER_LOCK];
    private static int total;
    private static int frames;
    private static boolean dead;

    public static void main(String[] args) throws Exception {
        shipX = EntityPlayer.class.getDeclaredField("xa");
        shipX.setAccessible(true);
        timer = BackShip.class.getDeclaredField("shootTime");
        timer.setAccessible(true);
        if (args.length == 0) {
            beamsStartLeft();
            shortcut();
            enemyInTheBeam();
            onTheSpot();
            firstBurst();
            elsewhere();
        } else { // apart, to run at the same time
            flying();
            leaving();
        }
        RulesTest.end();
    }

    private static void put(int x, int y) throws ReflectiveOperationException {
        shipX.setInt(Peek.player(), x);
        Peek.player().y = y;
    }

    private static void frame() {
        ExtraGame.frame(0);
        if (EntityPlayer.dead) {
            throw new IllegalStateException("dead before the first beam");
        }
    }

    /** The ship is here when the aim is locked. */
    private static void lockedAt(int x, int y, boolean wait) throws ReflectiveOperationException {
        RulesTest.quiet(1);
        Camera.speed = speed;
        ExtraGame.frame(0);
        put(x, y);
        ExtraGame.frame(0);
        Camera.scrollX = -52000;
        frame();
        if (!wait) { // the giant ship's timer does not run through the 250 frames in which nothing but the timer changes
            timer.setLong(Peek.giantShip(), 298000);
            frame();
            timer.setLong(Peek.giantShip(), 366000);
        }
        while (!BackShip.lock) {
            frame();
        }
    }

    /** One burst after {@link #lockedAt}: a direction is held from frame "from" on, as long as no edge is near. */
    private static void burst(int shield, int keys, int from) {
        Arrays.fill(hits, 0);
        total = 0;
        frames = 0;
        EntityPlayer.shield = shield;
        Entity ship = Peek.player();
        for (int i = 0; i < AFTER_LOCK && !EntityPlayer.dead; i++) {
            float x = EntityPlayer.xac;
            boolean edge = (keys & Keys.UP) != 0 && ship.y < TOP + 10 || (keys & Keys.DOWN) != 0 && ship.y > BOTTOM - 10
                    || (keys & Keys.LEFT) != 0 && x < LEFT + 20 || (keys & Keys.RIGHT) != 0 && x > RIGHT - 20;
            int before = EntityPlayer.shield;
            ExtraGame.frame(i >= from && !edge ? keys : 0);
            hits[i] = before - EntityPlayer.shield;
            total += hits[i];
            frames += hits[i] > 0 ? 1 : 0;
            if (i > 90 && ProjectilesManager.BSprojectiles.isEmpty()) {
                break; // the last beam is gone
            }
        }
        dead = EntityPlayer.dead;
    }

    /** Frames from the first touch to the death, by the hits of a ship that cannot die. 0: it lives. */
    private static int deadAfter(int shield) {
        int first = 0;
        while (hits[first] == 0) {
            if (++first == AFTER_LOCK) {
                return 0;
            }
        }
        int left = shield;
        for (int i = first; i < AFTER_LOCK; i++) {
            left -= hits[i];
            if (left < 0) {
                return i - first + 1;
            }
        }
        return 0;
    }

    private static final class Sum {
        int bursts;
        int touched;
        final int[] lives = new int[8];
        final int[] slowest = new int[8];
        final Map<Integer, Integer> deathAt7 = new TreeMap<>();
        final Map<Integer, Integer> firstTouch = new TreeMap<>();
        final Map<Integer, Integer> byHits = new TreeMap<>();
        final Map<Integer, Integer> byFrames = new TreeMap<>();
        int wrong;

        /** Plays the same burst with a ship that cannot die, and with each shield there is. */
        void add(int lockX, int lockY, int x, int y, int keys, int from) throws ReflectiveOperationException {
            lockedAt(lockX, lockY, false);
            put(x, y);
            burst(1_000_000, keys, from);
            bursts++;
            if (total == 0) {
                return;
            }
            touched++;
            byHits.merge(total, 1, Integer::sum);
            byFrames.merge(frames, 1, Integer::sum);
            int all = total;
            int[] after = new int[8];
            for (int shield = 0; shield <= 7; shield++) {
                after[shield] = deadAfter(shield);
                lives[shield] += after[shield] == 0 ? 1 : 0;
                slowest[shield] = Math.max(slowest[shield], after[shield]);
            }
            if (after[7] > 0) {
                deathAt7.merge(after[7], 1, Integer::sum);
            }
            int first = 0;
            while (hits[first] == 0) {
                first++;
            }
            firstTouch.merge(first + 1, 1, Integer::sum);
            for (int shield = 0; shield <= 7; shield++) {
                lockedAt(lockX, lockY, false);
                put(x, y);
                burst(shield, keys, from);
                boolean right = dead == all > shield && dead == after[shield] > 0 && (dead || EntityPlayer.shield == shield - all);
                wrong += right ? 0 : 1;
            }
        }

        private static String range(Map<Integer, Integer> counts) {
            int n = 0;
            for (int count : counts.values()) {
                n += count;
            }
            int middle = 0;
            int seen = 0;
            for (Map.Entry<Integer, Integer> e : counts.entrySet()) {
                if (seen * 2 < n) {
                    middle = e.getKey();
                }
                seen += e.getValue();
            }
            Integer[] keys = counts.keySet().toArray(new Integer[0]);
            return keys[0] + " to " + keys[keys.length - 1] + " (middle " + middle + ")";
        }

        void print(String what) {
            java.lang.System.out.printf(Locale.ROOT, "      %s: touched in %d of %d (%.1f %%), shields it takes %s, frames with a hit %s%n", what, touched, bursts,
                    100.0 * touched / bursts, range(byHits), range(byFrames));
            java.lang.System.out.println("        touched and alive with 0 to 7 shields: " + Arrays.toString(lives) + ", most frames from the first touch to the death: " + Arrays.toString(slowest));
            java.lang.System.out.println("        first touch, frames after the lock: " + range(firstTouch) + "; with 7 shields dead after " + range(deathAt7) + " frames");
        }
    }

    /** The bug behind everything here: a beam is aimed from x 188 but its own count of x starts at 0 (BackShipProjectiles.java:12, :20-22). */
    private static void beamsStartLeft() throws ReflectiveOperationException {
        lockedAt(1000, 200, false);
        while (ProjectilesManager.BSprojectiles.isEmpty()) {
            frame();
        }
        frame();
        StringBuilder places = new StringBuilder();
        for (Projectile p : ProjectilesManager.BSprojectiles.subList(0, 4)) {
            places.append(Math.round(p.x + Camera.scrollX)).append(" ");
        }
        // The spot is 857 right of 188. Each beam moves the whole part of 50 times its direction.
        RulesTest.check("beams after their first step, x on the screen: from 0 and not from 188", "49 49 44 38 ", places.toString());
    }

    private static void shortcut() throws ReflectiveOperationException {
        boolean same = true;
        for (int[] at : new int[][] {{915, 495}, {300, 200}, {1700, 800}, {500, 600}}) {
            lockedAt(at[0], at[1], true);
            burst(1_000_000, 0, 0);
            int[] waited = hits.clone();
            lockedAt(at[0], at[1], false);
            burst(1_000_000, 0, 0);
            same &= Arrays.equals(waited, hits);
        }
        RulesTest.check("the same hits with the giant ship's timer put forward", true, same);
    }

    private static void enemyInTheBeam() throws ReflectiveOperationException {
        Entity e = RulesTest.only(Peek.SNIPER, 1830, 495);
        lockedAt(1500, 495, false);
        EntityManager.Enemy.add(e);
        e.x = 1830 - Camera.scrollX;
        float far = 0;
        for (int i = 0; i < AFTER_LOCK && far < 20000; i++) {
            e.y = 495;
            float x = e.x;
            EntityPlayer.shield = 1000;
            ExtraGame.frame(0);
            far = e.x - x;
        }
        RulesTest.check("the beams also destroy enemies, no points", "true 0", (far > 49000) + " " + EntityPlayer.score);
    }

    private static void onTheSpot() throws ReflectiveOperationException {
        Sum all = new Sum();
        int[] places = new int[3];
        int[] missed = new int[3];
        for (int x = LEFT; x <= RIGHT; x += 19) {
            for (int y = TOP; y <= BOTTOM; y += 21) {
                int before = all.touched;
                all.add(x, y, x, y, 0, 0);
                int part = x < 500 ? 0 : x < 1000 ? 1 : 2;
                places[part]++;
                missed[part] += 1 - (all.touched - before);
            }
        }
        all.print("standing still on the aimed spot");
        java.lang.System.out.printf(Locale.ROOT, "        missed at ship x up to 499: %.0f %%, 500 to 999: %.0f %%, from 1000: %.0f %%%n", 100.0 * missed[0] / places[0],
                100.0 * missed[1] / places[1], 100.0 * missed[2] / places[2]);
        RulesTest.check("on the spot, real shields 0 to 7: dead exactly when there are more hits than shields", 0, all.wrong);
        RulesTest.check("on the spot, touched", "3143 of 3956", all.touched + " of " + all.bursts);
        RulesTest.check("on the spot, touched and alive with 0 to 7 shields", "[0, 0, 0, 0, 0, 0, 0, 0]", Arrays.toString(all.lives));
    }

    private static void firstBurst() throws ReflectiveOperationException {
        speed = 4100;
        Sum all = new Sum();
        for (int x = LEFT; x <= RIGHT; x += 38) {
            for (int y = TOP; y <= BOTTOM; y += 42) {
                all.add(x, y, x, y, 0, 0);
            }
        }
        speed = 4500;
        all.print("the same at the flight speed of the first burst");
        RulesTest.check("first burst, on the spot, real shields", 0, all.wrong);
        RulesTest.check("first burst, on the spot, touched and alive with 0 to 7 shields", "[0, 0, 0, 0, 0, 0, 0, 0]", Arrays.toString(all.lives));
    }

    private static void elsewhere() throws ReflectiveOperationException {
        Sum all = new Sum();
        for (int i = 0; i < 8000; i++) {
            all.add(anyX(), anyY(), anyX(), anyY(), 0, 0);
        }
        all.print("standing still, the aimed spot anywhere");
        RulesTest.check("elsewhere, real shields", 0, all.wrong);
        RulesTest.check("elsewhere, touched and alive with 0 to 7 shields", "1579: [0, 0, 0, 0, 0, 0, 0, 0]", all.touched + ": " + Arrays.toString(all.lives));
    }

    private static int anyX() {
        return LEFT + random.nextInt(RIGHT - LEFT + 1);
    }

    private static int anyY() {
        return TOP + random.nextInt(BOTTOM - TOP + 1);
    }

    private static void flying() throws ReflectiveOperationException {
        for (int slow = 0; slow <= 1; slow++) {
            Sum all = new Sum();
            for (int i = 0; i < 8000; i++) {
                // It starts to fly before, while or shortly after the beams come.
                all.add(anyX(), anyY(), anyX(), anyY(), DIRECTIONS[i % 8] | (slow == 1 ? Keys.SLOW : 0), 40 + random.nextInt(60));
            }
            all.print(slow == 0 ? "flying at full speed, 8 directions" : "the same with left shift, half speed");
            RulesTest.check("flying, real shields", 0, all.wrong);
            RulesTest.check("flying, touched and alive with 0 to 7 shields",
                    slow == 0 ? "2582: [0, 82, 143, 201, 258, 325, 379, 489]" : "2345: [0, 71, 145, 213, 280, 338, 399, 459]", all.touched + ": " + Arrays.toString(all.lives));
        }
    }

    /** The ship is on the spot and leaves some frames after the lock. */
    private static void leaving() throws ReflectiveOperationException {
        for (int from : new int[] {40, 50, 60, 65, 70, 75, 80, 85}) {
            Sum all = new Sum();
            for (int i = 0; i < 1000; i++) {
                int x = anyX();
                int y = anyY();
                // Up or down, to the side with more room.
                all.add(x, y, x, y, y > 495 ? Keys.UP : Keys.DOWN, from);
            }
            java.lang.System.out.println("      leaving up or down " + from + " frames after the lock: touched in " + all.touched + " of 1000, alive of those with 0 to 7 shields "
                    + Arrays.toString(all.lives));
            RulesTest.check("leaving, real shields", 0, all.wrong);
        }
    }
}
