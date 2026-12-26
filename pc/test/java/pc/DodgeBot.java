package pc;

import Entity.EntityPlayer;
import Entity.Peek;

/** A simple player for the tests, so that runs get far enough to see everything. Not the bot of the next ticket. */
public final class DodgeBot {
    private static final int AHEAD = 24;
    private final float[] now = new float[Peek.FIELDS * 4000];
    private float[] before = new float[now.length];
    private int count;

    /** @return the keys to hold for the next frames */
    public int keys() {
        count = Math.min(Peek.things(now), now.length);
        float px = EntityPlayer.xac;
        float py = EntityPlayer.yc;
        float camera = 10 + Game.Camera.speed / 500;
        boolean walls = EntityPlayer.xc > 49000;
        int best = 0;
        double lowest = Double.MAX_VALUE;
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                double cost = Math.abs(px + dx * 60 - 700) * 0.002 + Math.abs(py + dy * 60 - 495) * 0.004;
                float x = px;
                float y = py;
                for (int t = 1; t <= AHEAD; t++) {
                    x += dx * 10;
                    y += dy * 10;
                    if (walls && (y < 60 || y > 930 || x < 250)) {
                        cost += 1000.0 / t;
                    }
                    y = Math.max(0, Math.min(990, y));
                    x = Math.max(0, Math.min(1830, x));
                }
                for (int i = 0; i < count; i += Peek.FIELDS) {
                    cost += cost(i, px, py, dx * 10, dy * 10, camera);
                }
                if (cost < lowest) {
                    lowest = cost;
                    best = (dy < 0 ? Keys.UP : dy > 0 ? Keys.DOWN : 0) | (dx < 0 ? Keys.LEFT : dx > 0 ? Keys.RIGHT : 0);
                }
            }
        }
        return best | Keys.FIRE;
    }

    private double cost(int i, float px, float py, int dx, int dy, float camera) {
        int kind = (int) now[i];
        float x = now[i + 1];
        if (x > 2300 || x < -200) {
            return 0;
        }
        boolean item = kind >= Peek.POWER_UP && kind <= Peek.X_POINT;
        boolean bad = kind == Peek.ASTEROID || kind == Peek.POWER_DOWN || kind == Peek.ENEMY_SHOT;
        if (!item && !bad) {
            return 0;
        }
        float y = now[i + 2];
        float w = now[i + 3];
        float h = now[i + 4];
        float vx = kind == Peek.ENEMY_SHOT ? -camera - 5 : -camera;
        float vy = 0;
        if (kind == Peek.ENEMY_SHOT) {
            vx = EntityPlayer.xac - x == 0 ? vx : vx;
        }
        double cost = 0;
        for (int t = 1; t <= AHEAD; t += 2) {
            float ex = x + vx * t - (px + dx * t);
            float ey = y + vy * t - (py + dy * t);
            float margin = bad ? 14 : 0;
            if (ex < 90 + margin && ex + w > -margin && ey < 90 + margin && ey + h > -margin) {
                return bad ? 500.0 / t : -40.0 / t * (kind == Peek.POINT ? 0.3 : 1);
            }
        }
        if (item && x > px) {
            cost += Math.abs(y + h / 2 - (py + 45 + dy * 10)) * 0.0015;
        }
        return cost;
    }
}
