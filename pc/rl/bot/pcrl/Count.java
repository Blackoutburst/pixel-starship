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
    /** Choices looked ahead, {@link #STEPS} unless "~steps" says otherwise; places on each side of the grid; the last frame looked at. */
    private int steps = STEPS;
    private int side = 2 * steps + 1;
    private int last = F * (steps + 1);
    private static final float SPEED = 10;
    public static final float DEATH = 20;
    /**
     * 1: the look-ahead of round 1, "@old" after the name of a bot. 2: that of round 2, with the ship where the game puts it (see {@link #paths}), but an
     * item counted again each time a way comes back to it, "@round2". The bot online and results/round2 belong to 2. 3: each item counts once for a way.
     */
    int version = versionForAll;
    /** The same for every count: count=old or count=round2 with any command of run.sh. */
    static int versionForAll = 3;
    /**
     * Ticket #18, behind the name of a bot as "~sniper=0.1~items=2", see {@link Bot#named}; 1 (home 560) is the bot of ticket #17. gun, shotgun, sniper: how much a shot
     * counts that an enemy has not fired yet, since many enemies are shot before they fire. shield: what shield items are worth. hit: what a hit costs. home: where the ship
     * likes to be, from the left.
     */
    float gun = 1;
    float shotgun = 1;
    float sniper = 1;
    float shield = 1;
    float hit = 1;
    float home = 560;
    /**
     * Ticket #18, session 2. open: after the first choice a place is not worth only its best way, but this share (growing evenly from 0 at the first choice to the whole share at
     * the last) of the mean of all nine ways too, so places where many ways stay free are better than those with a single one. beyond: what a shotgun shot costs that crosses
     * the ship's place within a second AFTER the look-ahead ends, with each enemy's next volleys 101 frames apart. steps: choices looked ahead. after: before this second of
     * the run the bot is the one of ticket #17.
     */
    float open;
    float beyond;
    float after;
    private boolean on;

    private int wanted = STEPS;

    public Count() {
        size(STEPS);
    }

    private void size(int choices) {
        steps = choices;
        side = 2 * steps + 1;
        last = F * (steps + 1);
        anyTouched = false;
        bad = new float[steps][side * side * DIRECTIONS];
        good = new float[steps][side * side * DIRECTIONS];
        used = new boolean[steps][side * side];
        row = new float[steps + 1][side];
        next = new float[side * side];
        now = new float[side * side];
        nextGood = new float[1 << GOALS][side * side];
        nowGood = new float[1 << GOALS][side * side];
        touched = new byte[steps][side * side * DIRECTIONS];
        relevant = new int[steps + 1];
        placeX = new float[side];
        placeY = new float[side];
        pathX = new float[side * 3 * (F + 1)];
        pathY = new float[side * 3 * (F + 1)];
        wayX = new int[side * 3];
        wayY = new int[side * 3];
        maskX = new int[side * 3];
        maskY = new int[side * 3];
        between = new float[side * side];
        three = new float[side * side];
        threeGood = new float[side * side];
        fly = new float[last + 2];
        height = new float[last + 60];
        touchedIn = new boolean[steps];
        placeOfY = new int[side * 3];
        cellOfY = new int[side * 3];
        late = new float[side * side];
        nine = new float[side * side];
        nineGood = new float[side * side];
    }

    /** What the shots after the look-ahead cost at each last place, see {@link #beyond}. */
    private float[] late;
    /** The mean of what comes after the nine ways from a place, see {@link #open}. */
    private float[] nine;
    private float[] nineGood;

    void set(String name, float value) {
        switch (name) {
            case "gun" -> gun = value;
            case "shotgun" -> shotgun = value;
            case "sniper" -> sniper = value;
            case "shield" -> shield = value;
            case "hit" -> hit = value;
            case "home" -> home = value;
            case "open" -> open = value;
            case "beyond" -> beyond = value;
            case "after" -> after = value;
            case "steps" -> {
                wanted = (int) value;
                size(wanted);
            }
            default -> throw new IllegalArgumentException(name);
        }
    }

    private static final float RED = 51000;
    private static final float SHIFT = 22.5f;

    /** For each direction: danger alone, and danger with goals (items, targets, a good place). */
    public final float[] danger = new float[DIRECTIONS];
    public final float[] total = new float[DIRECTIONS];
    /** Danger of the first six frames of each direction. */
    public final float[] first = new float[DIRECTIONS];

    // Cost of going from place (i, j) in direction d during step k: [k][(i * side + j) * 9 + d].
    private float[][] bad;
    private float[][] good;
    /** Whether anything was added to bad or good for this place and step: most places are empty and quick to solve. */
    private boolean[][] used;
    private float[][] row;
    private float[] next;
    private float[] now;
    /** The same with goals, for each set of items already taken (only those that matter at this step, see {@link #relevant}). */
    private float[][] nextGood;
    private float[][] nowGood;
    /** The most items looked at, those worth most. More are left out, never counted twice. */
    static final int GOALS = 6;
    private final int[] goal = new int[GOALS];
    private int goals;
    /** What each set of goals is worth, negative as a cost. */
    private final float[] gain = new float[1 << GOALS];
    /** Which goals are touched on the way from a place: like {@link #good}, one bit for each. */
    private byte[][] touched;
    private boolean anyTouched;
    /** In step k only goals that can be taken before it and also in it or later make a difference. */
    private int[] relevant;
    private float[] placeX;
    private float[] placeY;
    // Where the ship is in each frame f of a step from place i, going -1, 0 or 1: [(i * 3 + a) * (F + 1) + f]. Clamped at the walls.
    private float[] pathX;
    private float[] pathY;
    private final float[] box = new float[F + 1];
    // The ways that touch the box on one axis: place * 3 + a, and in which frames.
    private int[] wayX;
    private int[] wayY;
    private int[] maskX;
    private int[] maskY;
    private float[] between;
    private float[] three;
    private float[] threeGood;
    /** How far the camera flies in n frames from now. */
    private float[] fly;
    private final float[] rockUntil = new float[80];
    private final int[] rockLeft = new int[80];
    private final Integer[] order = new Integer[400];
    /** Height of the enemy being looked at, in n frames. */
    private float[] height;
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

    private float worthNow(int kind, Screen s) {
        return kind >= 7 && kind <= 9 ? worth(kind, s) * shield : worth(kind, s);
    }

    public void see(Screen s, int pending) {
        on = s.time >= after * 60;
        if (steps != (on ? wanted : STEPS)) {
            size(on ? wanted : STEPS);
        }
        for (int n = 0; n < fly.length; n++) {
            int slow = Math.max(0, Math.min(n, 4500 - s.time));
            fly[n] = s.camera * n + 0.001f * slow * (slow + 1) + 0.002f * slow * (n - slow);
        }
        hitCost = s.shield == 0 ? DEATH : hit(s.shield) * hit;
        walls = s.distance + s.x + fly[last] > RED;
        float x = clampX(s.x + dx(pending) * SPEED * F, s);
        float y = clampY(s.y + dy(pending) * SPEED * F);
        for (int i = 0; i < side; i++) {
            placeX[i] = clampX(x + (i - steps) * SPEED * F, s);
            placeY[i] = clampY(y + (i - steps) * SPEED * F);
        }
        paths(pathX, placeX, walls ? -200 : 0, Screen.WIDTH - 90, version > 1);
        paths(pathY, placeY, 0, Screen.HEIGHT - 90, false);
        for (int k = 0; k < steps; k++) {
            for (int i = steps - k; i <= steps + k; i++) {
                Arrays.fill(used[k], i * side + steps - k, i * side + steps + k + 1, false);
                int from = (i * side + steps - k) * DIRECTIONS;
                int to = (i * side + steps + k + 1) * DIRECTIONS;
                Arrays.fill(bad[k], from, to, 0);
                Arrays.fill(good[k], from, to, 0);
            }
            Arrays.fill(row[k], 0);
        }
        Arrays.fill(row[steps], 0);
        rocks(s);
        for (int i = 0; i < s.bullets; i++) {
            float vx = s.bulletVx[i];
            float vy = s.bulletVy[i];
            add(s.bulletX[i] + vx, s.bulletY[i] + vy, vx, vy, true, 20, 20, 0, last, hitCost, false, false);
        }
        coming(s);
        beams(s);
        for (int i = 0; i < s.items; i++) {
            float worth = worthNow(s.itemKind[i], s);
            float size = s.itemSize[i];
            if (worth < 0 && !hitsOnly) {
                add(s.itemX[i], s.itemY[i], 0, 0, true, size, size, 0, last, -worth, false, true);
            } else if (worth > 0 && version < 3) {
                addGoal(s.itemX[i], s.itemY[i], size, -worth);
            }
        }
        goals(s, pending);
        if (walls) {
            edges(s);
        }
        if (on && beyond > 0) {
            beyond(s);
        }
        solve(s);
    }

    /** The volleys of the shotguns on the screen that come to a last place after the look-ahead has ended: the nearer and the sooner, the worse. */
    private void beyond(Screen s) {
        Arrays.fill(late, 0);
        for (int e = 0; e < s.enemies; e++) {
            if (s.enemyKind[e] != 2) {
                continue;
            }
            heights(2, s.enemyY[e], s.enemyDirection[e]);
            for (int b = nextShot(s, e); b < last + 24; b += 101) {
                for (int n = 0; n < 5; n++) {
                    for (int i = 0; i < side; i++) {
                        // Frames from the shot to this place, at the speed the camera has at the end.
                        float t = (Screen.WIDTH - 55 - placeX[i] - 45) / (s.camera - FAN_X[n]);
                        float wait = b + t - last;
                        float y = height[b] + 35 + FAN_Y[n] * t;
                        if (wait <= 0 || wait >= 60 || y < -20 || y > Screen.HEIGHT) {
                            continue;
                        }
                        for (int j = 0; j < side; j++) {
                            float off = Math.abs(placeY[j] + 45 - y - 10);
                            if (off < 90) {
                                late[i * side + j] += beyond * hitCost * (1 - wait / 60) * (1 - off / 90);
                            }
                        }
                    }
                }
            }
        }
    }

    /** Finds the items worth having and which ways touch them. */
    private void goals(Screen s, int pending) {
        if (anyTouched) {
            for (int k = 0; k < steps; k++) {
                for (int i = steps - k; i <= steps + k; i++) {
                    Arrays.fill(touched[k], (i * side + steps - k) * DIRECTIONS, (i * side + steps + k + 1) * DIRECTIONS, (byte) 0);
                }
            }
            anyTouched = false;
            Arrays.fill(touchedIn, false);
        }
        goals = 0;
        Arrays.fill(relevant, 0);
        if (version < 3) {
            return;
        }
        while (goals < GOALS) {
            int best = -1;
            for (int i = 0; i < s.items; i++) {
                boolean free = worthNow(s.itemKind[i], s) > 0 && (best < 0 || worthNow(s.itemKind[i], s) > worthNow(s.itemKind[best], s));
                for (int g = 0; free && g < goals; g++) {
                    free = goal[g] != i;
                }
                if (free && s.itemX[i] + s.itemSize[i] > s.x - last * SPEED && !takenBefore(s, pending, i)) {
                    best = i;
                }
            }
            if (best < 0) {
                break;
            }
            goal[goals++] = best;
        }
        int kept = 0;
        for (int g = 0; g < goals; g++) {
            int i = goal[g];
            goalBit = 1 << kept;
            goalFirst = steps;
            goalLast = -1;
            spread(null, s.itemX[i], s.itemY[i], 0, 0, true, s.itemSize[i], s.itemSize[i], 0, last, 0, false, true);
            if (goalLast < 0) {
                continue; // out of reach
            }
            anyTouched = true;
            for (int k = goalFirst + 1; k <= goalLast; k++) {
                relevant[k] |= goalBit;
            }
            goal[kept++] = i;
        }
        goals = kept;
        for (int set = 1; set < 1 << goals; set++) {
            int lowest = Integer.numberOfTrailingZeros(set);
            gain[set] = gain[set & (set - 1)] - worthNow(s.itemKind[goal[lowest]], s);
        }
    }

    /** In which steps an item can be touched at all. */
    private boolean[] touchedIn;
    private int[] placeOfY;
    private int[] cellOfY;

    /** The least of the nine ways from a place, each with its cost here and what comes after it. */
    private float leastWay(float[] cells, int way, float[] after, int at, float move) {
        float a = Math.min(cells[way] + after[at - side - 1] + move, cells[way + 1] + after[at - side] + move);
        float b = Math.min(cells[way + 2] + after[at - side + 1] + move, cells[way + 3] + after[at - 1] + move);
        float c = Math.min(cells[way + 4] + after[at], cells[way + 5] + after[at + 1] + move);
        float d = Math.min(cells[way + 6] + after[at + side - 1] + move, cells[way + 7] + after[at + side] + move);
        return Math.min(Math.min(Math.min(a, b), Math.min(c, d)), cells[way + 8] + after[at + side + 1] + move);
    }

    private int goalBit;
    private int goalFirst;
    private int goalLast;

    /** Whether the choice already made picks this item up. */
    private boolean takenBefore(Screen s, int pending, int i) {
        for (int f = 1; f <= F; f++) {
            float x = clampX(s.x + dx(pending) * SPEED * (f - 1), s);
            float y = clampY(s.y + dy(pending) * SPEED * f);
            float at = s.itemX[i] - fly[f];
            if (x + 90 > at && x < at + s.itemSize[i] && y + 90 > s.itemY[i] && y < s.itemY[i] + s.itemSize[i]) {
                return true;
            }
        }
        return false;
    }

    /** For {@link Check}: what the items bring on this way, after {@link #see}, as the look-ahead counts it. */
    float gainOf(int[] directions) {
        int i = steps;
        int j = steps;
        int taken = 0;
        float sum = 0;
        for (int k = 0; k < steps; k++) {
            int at = (i * side + j) * DIRECTIONS + directions[k];
            sum += good[k][at];
            taken |= touched[k][at];
            i += dx(directions[k]);
            j += dy(directions[k]);
        }
        return -sum - gain[taken];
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
            rockUntil[i] = last;
        }
        boolean piercing = s.power >= 6;
        // Shots are listed oldest first, so those in front come first.
        for (int n = 0; n < Math.min(s.shots, 90); n++) {
            float soonest = last;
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
        int latest = last - 6;
        for (int i = 0; i < s.enemies; i++) {
            int kind = s.enemyKind[i];
            int begin = nextShot(s, i);
            heights(kind, s.enemyY[i], s.enemyDirection[i]);
            target(s);
            if (kind == 1) {
                for (int b = begin; b < latest; b += 11) {
                    born(x, height[b] + 35, -6, 0, b, gun);
                }
            } else if (kind == 2) {
                if (begin < latest) {
                    float y = height[begin] + 35;
                    for (int n = 0; n < 5; n++) {
                        born(x, y, FAN_X[n], FAN_Y[n], begin, shotgun);
                    }
                }
            } else {
                int count = s.enemySince[i] < 0 ? 1 : 21 - s.enemyBurst[i];
                for (int b = begin; b < Math.min(latest, begin + count); b++) {
                    float y = height[b] + 35;
                    float ax = s.x + 45 - (x + 10);
                    float ay = s.y + 45 - y;
                    float length = (float) Math.sqrt(ax * ax + ay * ay) + 1e-3f;
                    born(x, y, ax / length * 9, ay / length * 21, b, sniper);
                }
            }
        }
    }

    /** An enemy's shot that is fired in frame b at this place of the screen. */
    private void born(float x, float y, float vx, float vy, int b, float likely) {
        add(x + fly[b] - vx * (b - 1), y - vy * (b - 1), vx, vy, true, 20, 20, b, last, hitCost * likely, false, false);
    }

    /** The giant ship's beams: those flying, and those that will come to the crosshair once it has stopped. Every frame in one costs a shield. */
    private void beams(Screen s) {
        for (int i = 0; i < s.beams; i++) {
            add(s.beamX[i] + s.beamVx[i] + s.camera, s.beamY[i] + s.beamVy[i], s.beamVx[i], s.beamVy[i], false, 50, 10, 0, last, hitCost, true, false);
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
                add(vx * (1 - b) + s.camera, y + vy * (1 - b), vx, vy, false, 50, 10, b, last, hitCost, true, false);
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
        if (version == 1) {
            spread(bad, x - 10, y - 1, vx, vy, flown, w + 14, h + 2, from, until, cost, each, whole);
        } else {
            // 1 pixel for rounding: the game cuts the ship's place to whole pixels (EntityPlayer.java:67).
            spread(bad, x - 1, y - 1, vx, vy, flown, w + 2, h + 2, from, until, cost, each, whole);
        }
    }

    /** An item as in rounds 1 and 2: the whole ship picks it up, but each time it comes back to it. Since round 3: {@link #goals}. */
    private void addGoal(float x, float y, float size, float cost) {
        spread(good, x, y, 0, 0, true, size, size, 0, last, cost, false, true);
    }

    private void spread(float[][] to, float x, float y, float vx, float vy, boolean flown, float w, float h, int from, int until, float cost,
            boolean each, boolean whole) {
        float low = whole ? 0 : SHIFT;
        float size = whole ? 90 : 45;
        for (int k = Math.max(0, (from - F) / F); k < steps; k++) {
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
            int iFrom = steps - k;
            int iTo = steps + k;
            // The boxes seen from a place, with the 60 pixels the ship itself can go.
            float left = Math.min(x0, x1) - low - size - 60;
            float right = Math.max(x0, x1) + w - low + 60;
            float top = Math.min(y0, y1) - low - size - 60;
            float bottom = Math.max(y0, y1) + h - low + 60;
            int jFrom = steps - k;
            int jTo = steps + k;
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
            int many = masks(wayX, maskX, pathX, iFrom, iTo, x, vx, flown, w, low, size, start, alive, version > 1);
            if (many == 0) {
                continue;
            }
            int manyY = masks(wayY, maskY, pathY, jFrom, jTo, y, vy, false, h, low, size, start, alive, false);
            float[] cells = to == null ? null : to[k];
            if (cells != null) {
                boolean[] here = used[k];
                for (int n = 0; n < manyY; n++) {
                    placeOfY[n] = wayY[n] / 3;
                    cellOfY[n] = placeOfY[n] * DIRECTIONS + wayY[n] % 3;
                }
                for (int m = 0; m < many; m++) {
                    int place = wayX[m] / 3 * side;
                    int cell = place * DIRECTIONS + wayX[m] % 3 * 3;
                    int mask = maskX[m];
                    for (int n = 0; n < manyY; n++) {
                        int both = mask & maskY[n];
                        // A rock or a bullet costs once, when it is touched; what touched before this step was counted there.
                        int hits = each ? both & ~1 : both & ~(both << 1) & ~1;
                        if (hits != 0) {
                            here[place + placeOfY[n]] = true;
                            cells[cell + cellOfY[n]] += each ? cost * Integer.bitCount(hits) : cost;
                        }
                    }
                }
                continue;
            }
            for (int m = 0; m < many; m++) {
                int i = wayX[m] / 3;
                int a = wayX[m] % 3;
                for (int n = 0; n < manyY; n++) {
                    int both = maskX[m] & maskY[n];
                    if ((both & ~1) != 0) {
                        int at = i * side + wayY[n] / 3;
                        used[k][at] = true;
                        touched[k][at * DIRECTIONS + a * 3 + wayY[n] % 3] |= (byte) goalBit;
                        touchedIn[k] = true;
                        goalFirst = Math.min(goalFirst, k);
                        goalLast = k;
                    }
                }
            }
        }
    }

    /**
     * Sideways the game draws and hits the ship where it was one frame before (EntityPlayer.java:67 comes before :79), up and down at once: "late".
     * In frame 0 a late ship is not known here, see {@link #masks}.
     */
    private void paths(float[] paths, float[] places, float least, float most, boolean late) {
        for (int i = 0; i < side; i++) {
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
        for (int k = 0; k < steps; k++) {
            int end = F * (k + 2);
            for (int i = steps - k; i <= steps + k; i++) {
                for (int a = 0; a < 3; a++) {
                    float x = placeX[i] + (a - 1) * SPEED * F;
                    // A little early: the game takes the ship's x of the frame before.
                    if (s.distance + fly[end] + x <= RED - 150) {
                        continue;
                    }
                    for (int j = steps - k; j <= steps + k; j++) {
                        if (x >= 100 && placeY[j] >= 56 + SPEED * F && placeY[j] <= 934 - SPEED * F) {
                            continue;
                        }
                        for (int b = 0; b < 3; b++) {
                            float y = placeY[j] + (b - 1) * SPEED * F;
                            if (x < 100 || y < 56 || y > 934) {
                                used[k][i * side + j] = true;
                                bad[k][(i * side + j) * DIRECTIONS + a * 3 + b] += DEATH * 2;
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
        for (int k = 0; k <= steps; k++) {
            float y = height[(int) (F * (k + 1) + flight)];
            float[] gains = row[k];
            for (int j = 0; j < side; j++) {
                float off = Math.abs(placeY[j] - y);
                if (off < near) {
                    gains[j] = Math.max(-0.16f, gains[j] - (off < 60 ? 0.07f : 0.02f));
                }
            }
        }
    }

    /** The least of the nine places around each place that can be reached in step k. */
    private void least3(float[] of, float[] to, int k) {
        for (int i = steps - k - 1; i <= steps + k + 1; i++) {
            for (int j = steps - k; j <= steps + k; j++) {
                int at = i * side + j;
                between[at] = Math.min(of[at - 1], Math.min(of[at], of[at + 1]));
            }
        }
        for (int i = steps - k; i <= steps + k; i++) {
            for (int j = steps - k; j <= steps + k; j++) {
                int at = i * side + j;
                to[at] = Math.min(between[at - side], Math.min(between[at], between[at + side]));
            }
        }
    }

    private void solve(Screen s) {
        for (int i = 0; i < side; i++) {
            for (int j = 0; j < side; j++) {
                float more = on && beyond > 0 ? late[i * side + j] : 0;
                next[i * side + j] = more;
                nextGood[0][i * side + j] = more + row[steps][j] + 0.25f * Math.abs(placeX[i] - home) / 560 + 0.35f * Math.abs(placeY[j] - 495) / 495;
            }
        }
        for (int k = steps - 1; k >= 0; k--) {
            solveDanger(k);
            // Every set of items that can be taken before this step and still matters.
            for (int set = relevant[k]; ; set = (set - 1) & relevant[k]) {
                solveGood(k, set);
                if (set == 0) {
                    break;
                }
            }
            float[] swap = next;
            next = now;
            now = swap;
            float[][] swapGood = nextGood;
            nextGood = nowGood;
            nowGood = swapGood;
        }
    }

    /** The mean of the nine places around each place. */
    private void mean3(float[] of, float[] to, int k) {
        for (int i = steps - k - 1; i <= steps + k + 1; i++) {
            for (int j = steps - k; j <= steps + k; j++) {
                int at = i * side + j;
                between[at] = of[at - 1] + of[at] + of[at + 1];
            }
        }
        for (int i = steps - k; i <= steps + k; i++) {
            for (int j = steps - k; j <= steps + k; j++) {
                int at = i * side + j;
                to[at] = (between[at - side] + between[at] + between[at + side]) / 9;
            }
        }
    }

    /** What the nine ways from a place cost in this step, on average. */
    private static float mean(float[] cells, int way) {
        return (cells[way] + cells[way + 1] + cells[way + 2] + cells[way + 3] + cells[way + 4] + cells[way + 5] + cells[way + 6] + cells[way + 7] + cells[way + 8]) / 9;
    }

    private void solveDanger(int k) {
        float[] cells = bad[k];
        float share = on ? open * k / (steps - 1) : 0;
        if (share > 0) {
            mean3(next, nine, k);
        }
        least3(next, three, k);
        for (int i = steps - k; i <= steps + k; i++) {
            for (int j = steps - k; j <= steps + k; j++) {
                int at = i * side + j;
                if (k > 0 && !used[k][at]) {
                    // Nothing here: the best of the nine places it can go to.
                    now[at] = share > 0 ? (1 - share) * three[at] + share * nine[at] : three[at];
                    continue;
                }
                if (k > 0) {
                    now[at] = leastWay(cells, at * DIRECTIONS, next, at, 0);
                    if (share > 0) {
                        now[at] = (1 - share) * now[at] + share * (nine[at] + mean(cells, at * DIRECTIONS));
                    }
                    continue;
                }
                float least = Float.MAX_VALUE;
                for (int d = 0; d < DIRECTIONS; d++) {
                    float cost = cells[at * DIRECTIONS + d];
                    float a = cost + next[at + (d / 3 - 1) * side + d % 3 - 1];
                    least = Math.min(least, a);
                    danger[d] = a;
                    first[d] = cost;
                }
                now[at] = least;
            }
        }
    }

    /** The best way from each place at step k when the items in "taken" are already gone. */
    private void solveGood(int k, int taken) {
        float[] cells = bad[k];
        float[] again = good[k];
        byte[] touch = touched[k];
        int later = relevant[k + 1];
        float[] same = nextGood[taken & later];
        float[] to = nowGood[taken];
        float share = on ? open * k / (steps - 1) : 0;
        if (share > 0) {
            mean3(same, nineGood, k);
        }
        least3(same, threeGood, k);
        // Nothing to pick up in this step: a shorter way to the same result ("again" is only used before round 3).
        boolean plain = k > 0 && version >= 3 && !touchedIn[k];
        for (int i = steps - k; i <= steps + k; i++) {
            for (int j = steps - k; j <= steps + k; j++) {
                int at = i * side + j;
                if (k > 0 && !used[k][at]) {
                    // Staying is free, moving costs a little.
                    float way = Math.min(same[at], threeGood[at] + 0.002f);
                    to[at] = (share > 0 ? (1 - share) * way + share * nineGood[at] : way) + row[k][j];
                    continue;
                }
                if (plain) {
                    float way = leastWay(cells, at * DIRECTIONS, same, at, 0.002f);
                    to[at] = (share > 0 ? (1 - share) * way + share * (nineGood[at] + mean(cells, at * DIRECTIONS)) : way) + row[k][j];
                    continue;
                }
                float least = Float.MAX_VALUE;
                float sum = 0;
                for (int d = 0; d < DIRECTIONS; d++) {
                    int way = at * DIRECTIONS + d;
                    int fresh = touch[way] & ~taken;
                    float b = cells[way] + (again[way] + gain[fresh]) + nextGood[(taken | fresh) & later][at + (d / 3 - 1) * side + d % 3 - 1] + (d == 4 ? 0 : 0.002f);
                    least = Math.min(least, b);
                    sum += b;
                    if (k == 0) {
                        total[d] = b;
                    }
                }
                to[at] = (share > 0 ? (1 - share) * least + share * sum / 9 : least) + row[k][j];
            }
        }
    }
}
