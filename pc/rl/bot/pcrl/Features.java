package pcrl;

/** Turns the {@link Screen} into the network's input. The list is in the README; both must change together with {@link #VERSION}. */
public final class Features {
    public static final int VERSION = 1;
    /** Where the nine costs with goals (Count.total) begin. */
    static final int TOTALS = 14 + 7 + 18 + 9;
    private static final int ENEMIES = 6;
    private static final int ITEMS = 4;
    private static final int ROWS = 15;
    public static final int SIZE = 14 + 7 + 18 + 27 + 3 + 8 + ENEMIES * 9 + ITEMS * 5 + ROWS * 3;

    public final Count count = new Count();
    private float[] to;
    private int at;
    private final boolean[] used = new boolean[300];

    private void put(float value) {
        to[at++] = Math.max(-3, Math.min(3, value));
    }

    private void put(boolean value) {
        to[at++] = value ? 1 : 0;
    }

    private static float least(float[] values) {
        float least = values[0];
        for (float value : values) {
            least = Math.min(least, value);
        }
        return least;
    }

    public void write(Screen s, int pending, float[] input) {
        to = input;
        at = 0;
        count.see(s, pending);
        // 14: the ship and the phase
        put(s.x / 960 - 1);
        put(s.y / 495 - 1);
        put(s.shield == 0);
        put(s.shield == 1);
        put(s.shield / 4f);
        put(s.power / 4f);
        put(s.power >= 6);
        put(s.power == 7);
        put((s.camera - 10) / 9);
        put(s.distance > 25000);
        put(s.distance + s.x > 51000);
        put(Math.max(0, Math.min(1, (51000 - s.distance - s.x) / 5000)));
        put(Math.min(3, s.score / 5000f));
        put(Math.min(3, s.enemies / 10f));
        // 7: the giant ship
        put(s.aiming >= 0);
        put(s.aiming < 0 ? 0 : s.aiming / 100f);
        put(s.locked >= 0);
        put(s.locked < 0 ? 0 : s.locked / 85f);
        put(s.locked < 0 ? 0 : (s.crossX - s.x) / 500);
        put(s.locked < 0 ? 0 : (s.crossY - s.y) / 500);
        put(s.beams > 0);
        // 18: the choice already made, and it as one of nine
        for (int d = 0; d < 9; d++) {
            put(d == pending);
        }
        float leastTotal = least(count.total);
        for (int d = 0; d < 9; d++) {
            put(count.total[d] < leastTotal + 0.02f);
        }
        // 27 + 3: what each direction costs, more than the best one
        float leastDanger = least(count.danger);
        for (int d = 0; d < 9; d++) {
            put((count.danger[d] - leastDanger) / 3);
        }
        for (int d = 0; d < 9; d++) {
            put(count.total[d] - leastTotal);
        }
        for (int d = 0; d < 9; d++) {
            put(count.first[d] / 5);
        }
        put(leastDanger / 5);
        put(leastTotal / 5);
        put(leastDanger >= Count.DEATH);
        // 8: how many of each enemy, how near the walls
        for (int kind = 1; kind <= 3; kind++) {
            int n = 0;
            for (int i = 0; i < s.enemies; i++) {
                n += s.enemyKind[i] == kind ? 1 : 0;
            }
            put(n / 5f);
        }
        put(s.x / 200);
        put((Screen.WIDTH - 90 - s.x) / 300);
        put(s.y / 200);
        put((Screen.HEIGHT - 90 - s.y) / 200);
        put(s.bullets / 50f);
        // 6 x 9: the enemies nearest in height
        java.util.Arrays.fill(used, 0, s.enemies, false);
        for (int n = 0; n < ENEMIES; n++) {
            int nearest = -1;
            for (int i = 0; i < s.enemies; i++) {
                if (!used[i] && (nearest < 0 || Math.abs(s.enemyY[i] - s.y) < Math.abs(s.enemyY[nearest] - s.y))) {
                    nearest = i;
                }
            }
            if (nearest < 0) {
                for (int i = 0; i < 9; i++) {
                    put(0);
                }
                continue;
            }
            used[nearest] = true;
            put(1);
            put((s.enemyY[nearest] - s.y) / 400);
            put((s.enemyX[nearest] - s.x) / 1000);
            put(s.enemyDirection[nearest]);
            put(s.enemyHits[nearest] / 5f);
            put(Math.min(1, Count.nextShot(s, nearest) / 60f));
            for (int kind = 1; kind <= 3; kind++) {
                put(s.enemyKind[nearest] == kind);
            }
        }
        // 4 x 5: the items worth most now, and the red ones
        java.util.Arrays.fill(used, 0, s.items, false);
        for (int n = 0; n < ITEMS; n++) {
            int best = -1;
            float most = 0;
            for (int i = 0; i < s.items; i++) {
                float worth = Math.abs(Count.worth(s.itemKind[i], s));
                if (!used[i] && worth > most && s.itemX[i] + s.itemSize[i] > s.x - 60) {
                    best = i;
                    most = worth;
                }
            }
            if (best < 0) {
                for (int i = 0; i < 5; i++) {
                    put(0);
                }
                continue;
            }
            used[best] = true;
            put(1);
            put((s.itemX[best] + s.itemSize[best] / 2 - s.x - 45) / 1000);
            put((s.itemY[best] + s.itemSize[best] / 2 - s.y - 45) / 500);
            put(Count.worth(s.itemKind[best], s) / 5);
            put(s.itemKind[best] >= 7 && s.itemKind[best] <= 9);
        }
        // 15 x 3: rows of 72 pixels: how near the next rock is, its hits, how many bullets come there
        for (int r = 0; r < ROWS; r++) {
            float top = r * 72;
            float near = 1920;
            int hits = 0;
            for (int i = 0; i < s.rocks; i++) {
                if (s.rockY[i] < top + 72 && s.rockY[i] + s.rockSize[i] > top && s.rockX[i] + s.rockSize[i] > s.x && s.rockX[i] - s.x < near) {
                    near = s.rockX[i] - s.x;
                    hits = s.rockHits[i];
                }
            }
            int bullets = 0;
            for (int i = 0; i < s.bullets; i++) {
                bullets += s.bulletY[i] + 10 >= top && s.bulletY[i] + 10 < top + 72 && s.bulletX[i] > s.x ? 1 : 0;
            }
            put(1 - near / 1920);
            put(hits / 5f);
            put(bullets / 5f);
        }
        if (at != SIZE) {
            throw new IllegalStateException(at + " inputs instead of " + SIZE);
        }
    }
}
