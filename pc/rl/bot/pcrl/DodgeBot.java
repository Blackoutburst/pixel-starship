package pcrl;

/**
 * The simple hand-written bot for comparison: looks 30 frames ahead along nine straight lines, avoids what is on the screen as it flies now, keeps off the
 * edges and the giant ship, leaves the lines of the giant ship's beams once the crosshair stands, goes for items and enemies. It knows no firing rhythm and does not plan turns.
 */
final class DodgeBot implements Bot {
    private static final int AHEAD = 30;

    @Override
    public int choose(Screen s, int pending) {
        float x0 = s.x + Count.dx(pending) * 60;
        float y0 = s.y + Count.dy(pending) * 60;
        int best = 4;
        float least = Float.MAX_VALUE;
        for (int d = 0; d < 9; d++) {
            float cost = Math.abs(x0 + Count.dx(d) * 60 - 600) * 0.002f + Math.abs(y0 + Count.dy(d) * 60 - 495) * 0.004f;
            boolean red = s.distance > 48000;
            for (int t = 2; t <= AHEAD; t += 2) {
                float x = x0 + Count.dx(d) * 10 * t;
                float y = y0 + Count.dy(d) * 10 * t;
                if (red && (x < 200 || y < 70 || y > 920)) {
                    cost += 1000f / t;
                }
                x = Math.max(0, Math.min(1830, x));
                y = Math.max(0, Math.min(990, y));
                int n = t + Env.FRAMES;
                float fly = s.camera * n;
                for (int i = 0; i < s.rocks; i++) {
                    cost += touch(s.rockX[i] - fly, s.rockY[i], s.rockSize[i], x, y, 10) ? 200f / t : 0;
                }
                for (int i = 0; i < s.bullets; i++) {
                    cost += touch(s.bulletX[i] - fly + s.bulletVx[i] * n, s.bulletY[i] + s.bulletVy[i] * n, 20, x, y, 10) ? 200f / t : 0;
                }
                for (int i = 0; i < s.items; i++) {
                    if (touch(s.itemX[i] - fly, s.itemY[i], s.itemSize[i], x, y, -22)) {
                        cost -= Count.worth(s.itemKind[i], s) * 10f / t;
                    }
                }
                if (s.locked >= 0 && inBeam(s, x, y)) {
                    cost += 60f / t;
                }
            }
            for (int i = 0; i < s.items; i++) {
                float worth = Count.worth(s.itemKind[i], s);
                if (worth > 0 && s.itemX[i] > x0) {
                    cost += Math.abs(s.itemY[i] + s.itemSize[i] / 2 - y0 - 45 - Count.dy(d) * 60) * 0.003f * Math.min(3, worth);
                }
            }
            for (int i = 0; i < s.enemies; i++) {
                cost += Math.min(300, Math.abs(s.enemyY[i] - y0 - Count.dy(d) * 60)) * 0.002f;
            }
            if (cost < least) {
                least = cost;
                best = d;
            }
        }
        return best;
    }

    /** Whether the ship here would lie on one of the four lines the beams will take. */
    private static boolean inBeam(Screen s, float x, float y) {
        for (int gun = 0; gun < 4; gun++) {
            float from = Count.gunY(gun);
            float slope = (s.crossY + 45 - from) / Math.max(1, s.crossX + 45 - 188);
            if (Math.abs(from + slope * (x + 45) - (y + 45)) < 60) {
                return true;
            }
        }
        return false;
    }

    private static boolean touch(float bx, float by, float size, float x, float y, float margin) {
        return x + 67.5f + margin > bx && x + 22.5f - margin < bx + size && y + 67.5f + margin > by && y + 22.5f - margin < by + size;
    }
}
