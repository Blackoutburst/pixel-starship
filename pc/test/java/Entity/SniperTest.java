package Entity;

import Game.Camera;
import Projectiles.Projectile;
import Projectiles.ProjectilesManager;
import java.lang.reflect.Field;
import java.util.Locale;
import pc.ExtraGame;
import pc.Keys;

/** Every sentence about the snipers in README.md, measured on the running game. */
public final class SniperTest {
    private static Field shipX;
    private static Field timer;

    public static void main(String[] args) throws Exception {
        shipX = EntityPlayer.class.getDeclaredField("xa");
        shipX.setAccessible(true);
        timer = SniperEnemy.class.getDeclaredField("shootTime");
        timer.setAccessible(true);
        moves();
        timing();
        speedOfBullets();
        aim();
        burst();
        damage();
        lives();
        howMany();
        RulesTest.end();
    }

    /** Only one sniper, at the right edge, its timer at the start; the ship here; the camera at this speed. */
    private static Entity sniper(int y, int x, int shipY, float speed) throws ReflectiveOperationException {
        Entity e = RulesTest.only(Peek.SNIPER, 1830, y);
        Camera.speed = speed;
        shipX.setInt(Peek.player(), x);
        Peek.player().y = shipY;
        EntityPlayer.shield = 1_000_000;
        timer.setLong(e, 0);
        ExtraGame.frame(0);
        e.y = y;
        return e;
    }

    private static void moves() throws ReflectiveOperationException {
        Entity e = sniper(300, 400, 495, 4500);
        float low = 9999;
        float high = -9999;
        float step = 0;
        float before = e.y;
        for (int i = 0; i < 1000; i++) {
            ExtraGame.frame(0);
            step = Math.max(step, Math.abs(e.y - before));
            before = e.y;
            low = Math.min(low, e.y);
            high = Math.max(high, e.y);
        }
        RulesTest.check("sniper: pixels per frame, highest and lowest y, x on the screen", "5.0 -5.0 995.0 1830",
                step + " " + low + " " + high + " " + Math.round(e.x + Camera.scrollX));
    }

    private static String shots(Entity e, int frames) {
        StringBuilder out = new StringBuilder();
        int since = 0;
        int length = 0;
        for (int i = 1; i <= frames; i++) {
            ProjectilesManager.Eprojectiles.clear();
            ExtraGame.frame(0);
            int now = ProjectilesManager.Eprojectiles.size();
            if (now > 0) {
                if (length++ == 0) {
                    out.append(i - since).append(":");
                    since = i;
                }
            } else if (length > 0) {
                out.append(length).append(" ");
                length = 0;
            }
        }
        return out.toString();
    }

    private static void timing() throws ReflectiveOperationException {
        // Its timer also runs on the way to the screen, where nothing sets it back.
        Entity e = RulesTest.only(Peek.SNIPER, 1830 + 3000, 495);
        EntityPlayer.shield = 1_000_000;
        int away = RulesTest.framesUntil(1000, 0, i -> e.x + Camera.scrollX <= 1830.01f && !ProjectilesManager.Eprojectiles.isEmpty());
        RulesTest.check("sniper: no shot on the way, the first in the frame it reaches the edge", true,
                away > 200 && ProjectilesManager.Eprojectiles.size() == 1);
        RulesTest.check("sniper: then waits and bullets, frames from start to start : bullets", "51:21 71:21 71:21 ", shots(e, 230));
    }

    private static Projectile oneBullet(Entity e) throws ReflectiveOperationException {
        ProjectilesManager.Eprojectiles.clear();
        timer.setLong(e, 60000);
        ExtraGame.frame(0);
        EntityManager.Enemy.clear();
        return ProjectilesManager.Eprojectiles.get(0);
    }

    private static void speedOfBullets() throws ReflectiveOperationException {
        Projectile p = oneBullet(sniper(495, 200, 500, 4500));
        float x = p.x + Camera.scrollX;
        ExtraGame.frame(0);
        RulesTest.check("sniper: level bullet, pixels per frame on the screen (9 of its own, 19 of the camera)", "-28", Math.round(p.x + Camera.scrollX - x) + "");
        p = oneBullet(sniper(100, 1815, 900, 4500));
        float y = p.y;
        ExtraGame.frame(0);
        RulesTest.check("sniper: steep bullet, pixels per frame down", "21", Math.round(p.y - y) + "");
        // Its corner is aimed at the middle of the ship, from where the ship is in this frame.
        Entity e = sniper(300, 700, 600, 4500);
        p = oneBullet(e);
        double wanted = Math.atan2(645 - (e.y + 35), 745 - (1830 + 35));
        RulesTest.check("sniper: aimed at the middle of the ship", true, Math.abs(Math.atan2(p.direction.y, p.direction.x) - wanted) < 0.002);
    }

    /** One bullet at a ship that stays or flies up or down. */
    private static void aim() throws ReflectiveOperationException {
        for (float speed : new float[] {2000, 4500}) {
            for (int keys : new int[] {0, Keys.UP}) {
                int[] n = new int[4];
                int[] hit = new int[4];
                int over = 0;
                int misses = 0;
                double part = 0;
                int parts = 0;
                for (int y = 5; y < 990; y += 35) {
                    for (int x = 100; x <= 1700; x += 50) {
                        for (int shipY = 60; shipY <= 930; shipY += 30) {
                            Entity e = sniper(y, x, shipY, speed);
                            Projectile p = oneBullet(e);
                            float from = p.y;
                            float way = shipY + 45 - from;
                            float last = p.y;
                            while (!p.remove && p.x + 10 > EntityPlayer.xc + 45) {
                                last = p.y;
                                ExtraGame.frame(keys);
                            }
                            boolean touched = EntityPlayer.shield < 1_000_000;
                            int far = Math.min(3, (int) Math.abs(way) / 100);
                            n[far]++;
                            hit[far] += touched ? 1 : 0;
                            if (keys == 0 && !touched) {
                                misses++;
                                over += Math.abs(last - from) > Math.abs(way) ? 1 : 0;
                            }
                            if (keys == 0 && !touched && Math.abs(way) > 100) {
                                part += (last - from) / way;
                                parts++;
                            }
                        }
                    }
                }
                StringBuilder out = new StringBuilder();
                for (int i = 0; i < 4; i++) {
                    out.append(Math.round(100f * hit[i] / n[i])).append(" ");
                }
                java.lang.System.out.printf(Locale.ROOT, "      sniper, camera %.0f per frame, ship %s: %% of bullets that hit when it is 0-99, 100-199, 200-299, 300 and more pixels higher or lower: %s%s%n",
                        10 + speed / 500, keys == 0 ? "stays" : "flies up", out,
                        keys == 0 ? "; misses that went too far up or down " + over + " of " + misses + ", mean part of the height reached " + part / parts : "");
                if (keys == 0) {
                    RulesTest.check("sniper: a bullet never goes further up or down than the ship is, it falls short", 0, over);
                    RulesTest.check("sniper: hits by height, ship stays", speed < 4500 ? "100 97 67 10 " : "99 39 0 0 ", out.toString());
                } else {
                    RulesTest.check("sniper: hits by height, ship flies up", speed < 4500 ? "0 2 3 3 " : "0 3 4 4 ", out.toString());
                }
            }
        }
    }

    /** A whole natural burst at a ship that stays. */
    private static void burst() throws ReflectiveOperationException {
        int n = 0;
        int none = 0;
        int sum = 0;
        int most = 0;
        int atLeastTwo = 0;
        for (int y = 5; y < 990; y += 35) {
            for (int x = 100; x <= 1700; x += 100) {
                for (int shipY = 60; shipY <= 930; shipY += 58) {
                    Entity e = sniper(y, x, shipY, 4500);
                    timer.setLong(e, 50000);
                    int before = EntityPlayer.shield;
                    RulesTest.framesUntil(21, 0, i -> false);
                    EntityManager.Enemy.clear();
                    RulesTest.framesUntil(100, 0, i -> false);
                    int hits = before - EntityPlayer.shield;
                    n++;
                    none += hits == 0 ? 1 : 0;
                    atLeastTwo += hits >= 2 ? 1 : 0;
                    sum += hits;
                    most = Math.max(most, hits);
                }
            }
        }
        java.lang.System.out.printf(Locale.ROOT, "      sniper, 21 bullets at a ship that stays, %d places: mean %.1f hits, most %d, none in %.0f %%, 2 or more in %.0f %%%n", n, (double) sum / n, most,
                100.0 * none / n, 100.0 * atLeastTwo / n);
        RulesTest.check("sniper burst: places, without a hit, hits, most", "7888 5034 45804 21", n + " " + none + " " + sum + " " + most);
    }

    private static void damage() throws ReflectiveOperationException {
        for (int shield = 1; shield >= 0; shield--) {
            Projectile p = oneBullet(sniper(495, 1000, 500, 4500));
            EntityPlayer.shield = shield;
            RulesTest.framesUntil(100, 0, i -> p.remove);
            RulesTest.check("sniper: a bullet at " + shield + " shields: shields, dead, bullet gone", "0 " + (shield == 0) + " true",
                    EntityPlayer.shield + " " + EntityPlayer.dead + " " + p.remove);
        }
    }

    private static void lives() throws ReflectiveOperationException {
        Entity e = sniper(495, 915, 495, 4500);
        EntityPlayer.up = 0;
        float x = e.x;
        for (int i = 0; i < 500 && e.x - x < 20000; i++) {
            e.y = 495;
            x = e.x;
            ExtraGame.frame(Keys.FIRE);
        }
        RulesTest.check("sniper: 5 shots, 5 points, then 50000 to 100000 further", "5 true", EntityPlayer.score + " " + (e.x - x >= 49900 && e.x - x <= 100100));
        e = sniper(495, 915, 495, 4500);
        EntityPlayer.up = 0;
        EntityPlayer.score = 1995;
        for (int i = 0; i < 500 && EntityPlayer.score < 2000; i++) {
            e.y = 495;
            x = e.x;
            ExtraGame.frame(Keys.FIRE);
        }
        RulesTest.check("sniper: the shot that makes it 2000 points still sends it 50000 to 100000 away", true, e.x - x >= 49900);
    }

    /** How long until snipers reach the edge when nobody shoots them, over many seeds. */
    private static void howMany() {
        float first = Float.MAX_VALUE;
        double[] by = new double[3];
        int[] at = {30000, 50000, 100000};
        for (int seed = 0; seed < 3000; seed++) {
            ExtraGame.start(seed);
            for (Entity e : EntityManager.Enemy) {
                if (Peek.kind(e) == Peek.SNIPER) {
                    first = Math.min(first, e.x);
                    for (int i = 0; i < 3; i++) {
                        by[i] += e.x <= at[i] ? 1 / 3000.0 : 0;
                    }
                }
            }
        }
        java.lang.System.out.printf(Locale.ROOT, "      snipers with a place up to x 30000, 50000, 100000: %.2f %.2f %.2f, first of all %.0f%n", by[0], by[1], by[2], first);
        RulesTest.check("snipers: 7, spread evenly over x 25000 to 100000", true,
                Math.abs(by[0] - 7 / 15.0) < 0.05 && Math.abs(by[1] - 7 / 3.0) < 0.05 && Math.abs(by[2] - 7) < 0.001 && first >= 25000 && first < 25100);
    }
}
