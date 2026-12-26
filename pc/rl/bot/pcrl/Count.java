package pcrl;

import java.util.Arrays;

/**
 * Looks 84 frames (1.4 s) ahead: for each of the nine directions, what the best way costs that begins with it. A way turns only where the bot
 * can turn: every {@link Env#FRAMES} frames, after the frames of the choice that is already made. So the places form a grid of 60 pixels, and
 * the best way through 13 choices is found exactly (dynamic programming). Every single frame between two places is looked at.
 *
 * <p>The numbers are not shields but "how bad": a hit costs little with many shields and much with none, the red power down costs more than a
 * shield when it takes the piercing shot, a deadly edge or the giant ship's line costs a life. See {@link #weights}.
 *
 * <p>Uses only {@link Screen}. What it does not know: rocks and enemies still beyond the edge, and where the sniper's next burst really goes
 * (it takes the ship's place now).
 */
public final class Count {
    public static final int DIRECTIONS = 9;
    static final int STEPS = 13;
    static final int F = Env.FRAMES;
    private static final int N = 2 * STEPS + 1;
    private static final int LAST = F * (STEPS + 1);
    private static final float SPEED = 10;
    public static final float DEATH = 20;
    /** The look-ahead as it was in round 1, only to measure what the correction in {@link #paths} changed: "@old" after the name of a bot. */
    boolean old = oldForAll;
    /** The same for every count: run.sh check count=old. */
    static boolean oldForAll;
    private static final float RED = 51000;
    private static final float SHIFT = 22.5f;

    /** For each direction: danger alone, and danger with goals (items, targets, a good place). */
    public final float[] danger = new float[DIRECTIONS];
    public final float[] total = new float[DIRECTIONS];
    /** Danger of the first six frames of each direction. */
    public final float[] first = new float[DIRECTIONS];

    // Cost of going from place (i, j) in direction d during step k: [k][(i * N + j) * 9 + d].
    private final float[][] bad = new float[STEPS][N * N * DIRECTIONS];
    private final float[][] good = new float[STEPS][N * N * DIRECTIONS];
    /** Whether anything was added to bad or good for this place and step: most places are empty and quick to solve. */
    private final boolean[][] used = new boolean[STEPS][N * N];
    private final float[][] row = new float[STEPS + 1][N];
    private float[] next = new float[N * N];
    private float[] now = new float[N * N];
    private float[] nextGood = new float[N * N];
    private float[] nowGood = new float[N * N];
    private final float[] placeX = new float[N];
    private final float[] placeY = new float[N];
    // Where the ship is in each frame f of a step from place i, going -1, 0 or 1: [(i * 3 + a) * (F + 1) + f]. Clamped at the walls.
    private final float[] pathX = new float[N * 3 * (F + 1)];
    private final float[] pathY = new float[N * 3 * (F + 1)];
    private final float[] box = new float[F + 1];
    // The ways that touch the box on one axis: place * 3 + a, and in which frames.
    private final int[] wayX = new int[N * 3];
    private final int[] wayY = new int[N * 3];
    private final int[] maskX = new int[N * 3];
    private final int[] maskY = new int[N * 3];
    private final float[] between = new float[N * N];
    private final float[] three = new float[N * N];
    private final float[] threeGood = new float[N * N];
    /** How far the camera flies in n frames from now. */
    private final float[] fly = new float[LAST + 2];
    private final float[] rockUntil = new float[80];
    private final int[] rockLeft = new int[80];
    private final Integer[] order = new Integer[400];
    /** Height of the enemy being looked at, in n frames. */
    private final float[] height = new float[LAST + 60];
    /** For {@link Check}: without the red power down, which costs no shield. */
    boolean hitsOnly;
    private float hitCost;
    private boolean walls;

    /** What one more hit costs with this many shields. */
    static float hit(int shield) {
        return shield == 0 ? DEATH : shield == 1 ? 3 : shield == 2 ? 1.6f : 1;
    }

    /** What an item is worth now (negative: bad). Rules: PowerUp.java:25, GoldPower.java:25, UltimatePower.java:21, Shield.java:25, GoldShield.java:25. */
    static float worth(int kind, Screen s) {
        switch (kind) {
            case 4: return s.power < 5 ? 3 : 0;
            case 5: return s.power < 6 ? 12 : 0;
            case 6: return s.power == 6 ? 10 : 0;
            case 7: return s.shield < 3 ? s.shield == 0 ? 5 : 2.5f : 0;
            case 8: return s.shield < 5 ? 5 : 0;
            case 9: return s.shield < 7 ? 7 : 0;
            case 10: return 0.15f;
            case 11: return 1;
            default: return s.power == 6 ? -8 : s.power == 7 ? -4 : s.power > 0 ? -2.5f : 0;
        }
    }

    public void see(Screen s, int pending) {
        for (int n = 0; n < fly.length; n++) {
            int slow = Math.max(0, Math.min(n, 4500 - s.time));
            fly[n] = s.camera * n + 0.001f * slow * (slow + 1) + 0.002f * slow * (n - slow);
        }
        hitCost = hit(s.shield);
        walls = s.distance + s.x + fly[LAST] > RED;
        float x = clampX(s.x + dx(pending) * SPEED * F, s);
        float y = clampY(s.y + dy(pending) * SPEED * F);
        for (int i = 0; i < N; i++) {
            placeX[i] = clampX(x + (i - STEPS) * SPEED * F, s);
            placeY[i] = clampY(y + (i - STEPS) * SPEED * F);
        }
        paths(pathX, placeX, walls ? -200 : 0, Screen.WIDTH - 90, !old);
        paths(pathY, placeY, 0, Screen.HEIGHT - 90, false);
        for (int k = 0; k < STEPS; k++) {
            for (int i = STEPS - k; i <= STEPS + k; i++) {
                Arrays.fill(used[k], i * N + STEPS - k, i * N + STEPS + k + 1, false);
                int from = (i * N + STEPS - k) * DIRECTIONS;
                int to = (i * N + STEPS + k + 1) * DIRECTIONS;
                Arrays.fill(bad[k], from, to, 0);
                Arrays.fill(good[k], from, to, 0);
            }
            Arrays.fill(row[k], 0);
        }
        Arrays.fill(row[STEPS], 0);
        rocks(s);
        for (int i = 0; i < s.bullets; i++) {
            float vx = s.bulletVx[i];
            float vy = s.bulletVy[i];
            add(s.bulletX[i] + vx, s.bulletY[i] + vy, vx, vy, true, 20, 20, 0, LAST, hitCost, false, false);
        }
        coming(s);
        beams(s);
        for (int i = 0; i < s.items; i++) {
            float worth = worth(s.itemKind[i], s);
            float size = s.itemSize[i];
            if (worth < 0 && !hitsOnly) {
                add(s.itemX[i], s.itemY[i], 0, 0, true, size, size, 0, LAST, -worth, false, true);
            } else if (worth > 0) {
                addGoal(s.itemX[i], s.itemY[i], size, -worth);
            }
        }
        if (walls) {
            edges(s);
        }
        solve(s);
    }

    private float clampX(float x, Screen s) {
        return Math.min(Screen.WIDTH - 90, s.distance + x < RED ? Math.max(0, x) : x);
    }

    private static float clampY(float y) {
        return Math.max(0, Math.min(Screen.HEIGHT - 90, y));
    }

    static int dx(int direction) {
        return direction / 3 - 1;
    }

    static int dy(int direction) {
        return direction % 3 - 1;
    }

    /** Rocks, without those that shots already flying will destroy before. */
    private void rocks(Screen s) {
        for (int i = 0; i < s.rocks; i++) {
            rockLeft[i] = s.rockHits[i];
            rockUntil[i] = LAST;
        }
        boolean piercing = s.power >= 6;
        // Shots are listed oldest first, so those in front come first.
        for (int n = 0; n < Math.min(s.shots, 90); n++) {
            float soonest = LAST;
            int struck = -1;
            float vx = s.shotVx[n] - s.camera;
            for (int i = 0; i < s.rocks; i++) {
                if (rockLeft[i] <= 0 || s.rockX[i] + s.rockSize[i] < s.shotX[n]) {
                    continue;
                }
                float t = Math.max(0, (s.rockX[i] - s.shotX[n] - 50) / (s.shotVx[n] - s.rockVx[i]));
                float at = s.shotY[n] + (s.shotVy[n] - s.rockVy[i]) * t;
                if (at + 10 > s.rockY[i] && at < s.rockY[i] + s.rockSize[i] && s.shotX[n] + vx * t < Screen.WIDTH - 40) {
                    if (piercing) {
                        rockLeft[i] -= 2;
                        if (rockLeft[i] <= 0) {
                            rockUntil[i] = t + 3;
                        }
                    } else if (t < soonest) {
                        soonest = t;
                        struck = i;
                    }
                }
            }
            if (struck >= 0 && --rockLeft[struck] <= 0) {
                rockUntil[struck] = soonest + 1;
            }
        }
        for (int i = 0; i < s.rocks; i++) {
            float vx = s.rockVx[i];
            float vy = s.rockVy[i];
            add(s.rockX[i] + vx, s.rockY[i] + vy, vx, vy, true, s.rockSize[i], s.rockSize[i], 0, (int) rockUntil[i], hitCost, false, false);
        }
    }

    /** Where an enemy will be in the next frames: it turns after it has passed the top or bottom. */
    private void heights(int kind, float y, int direction) {
        float speed = kind == 1 ? 10 : kind == 2 ? 3 : 5;
        height[0] = y;
        for (int n = 1; n < height.length; n++) {
            y += direction * speed;
            if (y + 90 > Screen.HEIGHT) {
                direction = -1;
            }
            if (y < 0) {
                direction = 1;
            }
            height[n] = y;
        }
    }

    /** Frames until this enemy's next shot (or round of shots), from what was seen. */
    static int nextShot(Screen s, int i) {
        if (s.enemySince[i] < 0) {
            return Math.max(1, (int) Math.ceil((s.enemyX[i] - (Screen.WIDTH - 90)) / s.camera));
        }
        int kind = s.enemyKind[i];
        if (kind == 3) {
            return s.enemyBurst[i] > 0 ? 1 : Math.max(1, 51 - s.enemySince[i]);
        }
        return Math.max(1, (kind == 1 ? 11 : 101) - s.enemySince[i]);
    }

    private static final float[] FAN_X = new float[5];
    private static final float[] FAN_Y = new float[5];

    static {
        int p = 70;
        for (int i = 0; i < 5; i++) {
            p -= 24;
            FAN_X[i] = (float) Math.cos(Math.toRadians(190 + p)) * 1.2f * 3;
            FAN_Y[i] = (float) Math.sin(Math.toRadians(190 + p)) * 1.2f * 7;
        }
    }

    /** The shots that enemies on the screen will fire. */
    private void coming(Screen s) {
        float x = Screen.WIDTH - 90 + 35;
        // Later than this a shot does not get to the ship's reach any more.
        int latest = LAST - 6;
        for (int i = 0; i < s.enemies; i++) {
            int kind = s.enemyKind[i];
            int begin = nextShot(s, i);
            heights(kind, s.enemyY[i], s.enemyDirection[i]);
            target(s);
            if (kind == 1) {
                for (int b = begin; b < latest; b += 11) {
                    born(x, height[b] + 35, -6, 0, b);
                }
            } else if (kind == 2) {
                if (begin < latest) {
                    float y = height[begin] + 35;
                    for (int n = 0; n < 5; n++) {
                        born(x, y, FAN_X[n], FAN_Y[n], begin);
                    }
                }
            } else {
                int count = s.enemySince[i] < 0 ? 1 : 21 - s.enemyBurst[i];
                for (int b = begin; b < Math.min(latest, begin + count); b++) {
                    float y = height[b] + 35;
                    float ax = s.x + 45 - (x + 10);
                    float ay = s.y + 45 - y;
                    float length = (float) Math.sqrt(ax * ax + ay * ay) + 1e-3f;
                    born(x, y, ax / length * 9, ay / length * 21, b);
                }
            }
        }
    }

    /** An enemy's shot that is fired in frame b at this place of the screen. */
    private void born(float x, float y, float vx, float vy, int b) {
        add(x + fly[b] - vx * (b - 1), y - vy * (b - 1), vx, vy, true, 20, 20, b, LAST, hitCost, false, false);
    }

    /** The giant ship's beams: those flying, and those that will come to the crosshair once it has stopped. Every frame in one costs a shield. */
    private void beams(Screen s) {
        for (int i = 0; i < s.beams; i++) {
            add(s.beamX[i] + s.beamVx[i] + s.camera, s.beamY[i] + s.beamVy[i], s.beamVx[i], s.beamVy[i], false, 50, 10, 0, LAST, hitCost, true, false);
        }
        if (s.locked < 0) {
            return;
        }
        // They are aimed from the guns at x 188 but fly from the left edge (BackShipProjectiles.xa starts at 0), so they meet 188 pixels
        // left of the crosshair.
        for (int gun = 0; gun < 4; gun++) {
            float y = gunY(gun);
            float ax = s.crossX + 45 - 188;
            float ay = s.crossY + 45 - (gun == 0 ? 135 : gun == 1 ? 410 : gun == 2 ? 670 : 940);
            float length = (float) Math.sqrt(ax * ax + ay * ay) + 1e-3f;
            float vx = (int) (ax / length * 50);
            float vy = ay / length * 50;
            for (int b = Math.max(1, LOCK_TO_FIRE - s.locked); b <= LOCK_TO_FIRE + 17 - s.locked; b++) {
                add(vx * (1 - b) + s.camera, y + vy * (1 - b), vx, vy, false, 50, 10, b, LAST, hitCost, true, false);
            }
        }
    }

    /** Frames from the crosshair's stop to the first beams (BackShip.java:47, :95); they come in 18 frames. */
    static final int LOCK_TO_FIRE = 67;

    static float gunY(int gun) {
        return gun == 0 ? 135 : gun == 1 ? 400 : gun == 2 ? 680 : 940;
    }

    /**
     * A box that moves evenly. The ship is compared with it at every frame from "from" to "until". The frames follow the game's order: shots and
     * rocks move, then hit the ship where it was a frame before, so callers move them one frame on.
     */
    private void add(float x, float y, float vx, float vy, boolean flown, float w, float h, int from, int until, float cost, boolean each, boolean whole) {
        if (old) {
            spread(bad, x - 10, y - 1, vx, vy, flown, w + 14, h + 2, from, until, cost, each, whole);
        } else {
            // 1 pixel for rounding: the game cuts the ship's place to whole pixels (EntityPlayer.java:67).
            spread(bad, x - 1, y - 1, vx, vy, flown, w + 2, h + 2, from, until, cost, each, whole);
        }
    }

    /** An item: the whole ship picks it up. Counted for the goals only. */
    private void addGoal(float x, float y, float size, float cost) {
        spread(good, x, y, 0, 0, true, size, size, 0, LAST, cost, false, true);
    }

    private void spread(float[][] to, float x, float y, float vx, float vy, boolean flown, float w, float h, int from, int until, float cost,
            boolean each, boolean whole) {
        float low = whole ? 0 : SHIFT;
        float size = whole ? 90 : 45;
        for (int k = Math.max(0, (from - F) / F); k < STEPS; k++) {
            int start = F * (k + 1);
            if (start > until) {
                return;
            }
            float x0 = x + vx * start - (flown ? fly[start] : 0);
            float x1 = x + vx * (start + F) - (flown ? fly[start + F] : 0);
            float y0 = y + vy * start;
            float y1 = y + vy * (start + F);
            if (flown && x0 + w < -30) {
                return;
            }
            int iFrom = STEPS - k;
            int iTo = STEPS + k;
            // The boxes seen from a place, with the 60 pixels the ship itself can go.
            float left = Math.min(x0, x1) - low - size - 60;
            float right = Math.max(x0, x1) + w - low + 60;
            float top = Math.min(y0, y1) - low - size - 60;
            float bottom = Math.max(y0, y1) + h - low + 60;
            int jFrom = STEPS - k;
            int jTo = STEPS + k;
            if (placeX[iTo] < left || placeX[iFrom] > right || placeY[jTo] < top || placeY[jFrom] > bottom) {
                continue;
            }
            while (iFrom <= iTo && placeX[iFrom] < left) iFrom++;
            while (iFrom <= iTo && placeX[iTo] > right) iTo--;
            if (iFrom > iTo) {
                continue;
            }
            while (jFrom <= jTo && placeY[jFrom] < top) jFrom++;
            while (jFrom <= jTo && placeY[jTo] > bottom) jTo--;
            if (jFrom > jTo) {
                continue;
            }
            int alive = 0;
            for (int f = 0; f <= F; f++) {
                if (start + f >= from && start + f <= until) {
                    alive |= 1 << f;
                }
            }
            int many = masks(wayX, maskX, pathX, iFrom, iTo, x, vx, flown, w, low, size, start, alive, !old);
            if (many == 0) {
                continue;
            }
            int manyY = masks(wayY, maskY, pathY, jFrom, jTo, y, vy, false, h, low, size, start, alive, false);
            float[] cells = to[k];
            for (int m = 0; m < many; m++) {
                int i = wayX[m] / 3;
                int a = wayX[m] % 3;
                for (int n = 0; n < manyY; n++) {
                    int both = maskX[m] & maskY[n];
                    // A rock or a bullet costs once, when it is touched; what touched before this step was counted there.
                    int hits = each ? both & ~1 : both & ~(both << 1) & ~1;
                    if (hits != 0) {
                        int at = i * N + wayY[n] / 3;
                        used[k][at] = true;
                        cells[at * DIRECTIONS + a * 3 + wayY[n] % 3] += each ? cost * Integer.bitCount(hits) : cost;
                    }
                }
            }
        }
    }

    /**
     * Sideways the game draws and hits the ship where it was one frame before (EntityPlayer.java:67 comes before :79), up and down at once: "late".
     * In frame 0 a late ship is not known here, see {@link #masks}.
     */
    private static void paths(float[] paths, float[] places, float least, float most, boolean late) {
        for (int i = 0; i < N; i++) {
            for (int a = 0; a < 3; a++) {
                for (int f = 0; f <= F; f++) {
                    float moved = SPEED * (late ? Math.max(0, f - 1) : f);
                    paths[(i * 3 + a) * (F + 1) + f] = Math.max(least, Math.min(most, places[i] + (a - 1) * moved));
                }
            }
        }
    }

    /** Bit f: in frame start + f the ship, gone from this place in this direction, overlaps the box on this axis. Returns how many ways do. */
    private int masks(int[] ways, int[] masks, float[] paths, int from, int to, float at, float v, boolean flown, float length, float low, float size,
            int start, int alive, boolean late) {
        for (int f = 0; f <= F; f++) {
            box[f] = at + v * (start + f) - (flown ? fly[start + f] : 0) - low;
        }
        int many = 0;
        for (int way = from * 3; way < to * 3 + 3; way++) {
            int mask = 0;
            for (int f = 0; f <= F; f++) {
                float p = paths[way * (F + 1) + f];
                // A late ship came to its first place from the left, the right or neither: only what it touches in every case was surely counted in
                // the step before.
                float more = late && f == 0 ? SPEED : 0;
                if (p - more + size > box[f] && p + more < box[f] + length) {
                    mask |= 1 << f;
                }
            }
            mask &= alive;
            if (mask != 0) {
                ways[many] = way;
                masks[many++] = mask;
            }
        }
        return many;
    }

    /** After the red warning: top, bottom and the giant ship's line kill (EntityPlayer.java:110-121). */
    private void edges(Screen s) {
        for (int k = 0; k < STEPS; k++) {
            int end = F * (k + 2);
            for (int i = STEPS - k; i <= STEPS + k; i++) {
                for (int a = 0; a < 3; a++) {
                    float x = placeX[i] + (a - 1) * SPEED * F;
                    // A little early: the game takes the ship's x of the frame before.
                    if (s.distance + fly[end] + x <= RED - 150) {
                        continue;
                    }
                    for (int j = STEPS - k; j <= STEPS + k; j++) {
                        if (x >= 100 && placeY[j] >= 56 + SPEED * F && placeY[j] <= 934 - SPEED * F) {
                            continue;
                        }
                        for (int b = 0; b < 3; b++) {
                            float y = placeY[j] + (b - 1) * SPEED * F;
                            if (x < 100 || y < 56 || y > 934) {
                                used[k][i * N + j] = true;
                                bad[k][(i * N + j) * DIRECTIONS + a * 3 + b] += DEATH * 2;
                            }
                        }
                    }
                }
            }
        }
    }

    /** A small gain for standing where the straight shots meet the enemy being looked at. */
    private void target(Screen s) {
        float flight = Math.max(0, (Screen.WIDTH - 140 - s.x) / (60 - s.camera));
        float near = s.power >= 3 ? 200 : 60;
        for (int k = 0; k <= STEPS; k++) {
            float y = height[(int) (F * (k + 1) + flight)];
            float[] gains = row[k];
            for (int j = 0; j < N; j++) {
                float off = Math.abs(placeY[j] - y);
                if (off < near) {
                    gains[j] = Math.max(-0.16f, gains[j] - (off < 60 ? 0.07f : 0.02f));
                }
            }
        }
    }

    /** The least of the nine places around each place that can be reached in step k. */
    private void least3(float[] of, float[] to, int k) {
        for (int i = STEPS - k - 1; i <= STEPS + k + 1; i++) {
            for (int j = STEPS - k; j <= STEPS + k; j++) {
                int at = i * N + j;
                between[at] = Math.min(of[at - 1], Math.min(of[at], of[at + 1]));
            }
        }
        for (int i = STEPS - k; i <= STEPS + k; i++) {
            for (int j = STEPS - k; j <= STEPS + k; j++) {
                int at = i * N + j;
                to[at] = Math.min(between[at - N], Math.min(between[at], between[at + N]));
            }
        }
    }

    private void solve(Screen s) {
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {
                next[i * N + j] = 0;
                nextGood[i * N + j] = row[STEPS][j] + 0.25f * Math.abs(placeX[i] - 560) / 560 + 0.35f * Math.abs(placeY[j] - 495) / 495;
            }
        }
        for (int k = STEPS - 1; k >= 0; k--) {
            float[] cells = bad[k];
            float[] goals = good[k];
            least3(next, three, k);
            least3(nextGood, threeGood, k);
            for (int i = STEPS - k; i <= STEPS + k; i++) {
                for (int j = STEPS - k; j <= STEPS + k; j++) {
                    int at = i * N + j;
                    if (k > 0 && !used[k][at]) {
                        // Nothing here: the best of the nine places it can go to. Staying is free, moving costs a little.
                        now[at] = three[at];
                        nowGood[at] = Math.min(nextGood[at], threeGood[at] + 0.002f) + row[k][j];
                        continue;
                    }
                    float least = Float.MAX_VALUE;
                    float leastGood = Float.MAX_VALUE;
                    for (int d = 0; d < DIRECTIONS; d++) {
                        int to = at + (d / 3 - 1) * N + d % 3 - 1;
                        float cost = cells[at * DIRECTIONS + d];
                        float a = cost + next[to];
                        float b = cost + goals[at * DIRECTIONS + d] + nextGood[to] + (d == 4 ? 0 : 0.002f);
                        least = Math.min(least, a);
                        leastGood = Math.min(leastGood, b);
                        if (k == 0) {
                            danger[d] = a;
                            total[d] = b;
                            first[d] = cost;
                        }
                    }
                    now[at] = least;
                    nowGood[at] = leastGood + row[k][j];
                }
            }
            float[] swap = next;
            next = now;
            now = swap;
            swap = nextGood;
            nextGood = nowGood;
            nowGood = swap;
        }
    }
}
