package Entity;

import Game.Camera;
import Projectiles.Projectile;
import Projectiles.ProjectilesManager;
import java.util.Arrays;
import java.util.List;
import pc.ExtraGame;
import pcrl.Screen;
import pcrl.Sim;

/** The PC game for the bot. Lies in the package of the legacy game to read its fields; changes no rule. */
public final class RlGame implements Sim {
    private static final int WIDTH = Screen.WIDTH;
    private int time;
    private float beforeX;
    private float beforeY;
    // Watching the enemies: by their place in the game's list, forgotten when they leave the screen.
    private float[] lastY = new float[0];
    private int[] direction = new int[0];
    private int[] since = new int[0];
    private int[] burst = new int[0];
    private boolean[] seen = new boolean[0];
    private int aiming;
    private int locked;

    @Override
    public void reset(long seed) {
        ExtraGame.start(seed);
        time = 0;
        aiming = locked = Screen.UNKNOWN;
        Arrays.fill(seen, false);
        watch();
    }

    @Override
    public void late(int distance, int power, int shield, int score, boolean rare, java.util.Random random) {
        // Frames of flight for this distance: 10 per frame + 0.001 n^2 up to 4500 frames, then 19.
        double n = distance < 65250 ? (-10 + Math.sqrt(100 + 0.004 * distance)) / 0.002 : 4500 + (distance - 65250) / 19.0;
        time = (int) n;
        Camera.speed = Math.min(4500, time);
        Camera.scrollX = -distance;
        EntityPlayer.up = power;
        EntityPlayer.shield = shield;
        EntityPlayer.score = score;
        for (Entity e : EntityManager.asteroids) {
            if (e instanceof PowerDown) {
                e.x = Math.max(e.x, distance + 2000 + random.nextInt(20000));
            } else {
                e.x += distance;
            }
        }
        placeEnemies(distance, score, random);
        for (Entity e : EntityManager.Items) {
            e.x += distance;
        }
        // The waves this score has brought by now.
        int waves = Math.max(0, (score - 1) / 1000);
        for (int i = 0; i < waves; i++) {
            EntityManager.update();
        }
        placeEnemies(distance, score, random);
        for (Entity e : EntityManager.Items) {
            int every = e instanceof PowerUp ? 20000 : e instanceof Shield ? 10000 : e instanceof GoldPower ? 87000 : e instanceof GoldShield ? 62000
                    : e instanceof UltimatePower ? 350000 : e instanceof UltimateShield ? 125000 : e instanceof XPoint ? 30000 : 5000;
            e.x = distance + 2000 + random.nextInt(every);
            if (rare && (e instanceof GoldPower || e instanceof UltimatePower || e instanceof UltimateShield) && random.nextInt(2) == 0) {
                e.x = distance + 1500 + random.nextInt(4000);
            }
        }
        if (rare) {
            for (Entity e : EntityManager.asteroids) {
                if (e instanceof PowerDown && random.nextInt(2) == 0) {
                    e.x = distance + 1500 + random.nextInt(6000);
                }
            }
        }
        watch();
    }

    private static void placeEnemies(int distance, int score, java.util.Random random) {
        int back = score < 2000 ? 100000 : 20000;
        for (Entity e : EntityManager.Enemy) {
            if (e.x < distance + 2500) {
                e.x = distance + 2500 + random.nextInt(back);
            }
        }
    }

    @Override
    public boolean frame(int keys) {
        beforeX = EntityPlayer.xc;
        beforeY = EntityPlayer.yc;
        Counting counting = Counting.ON.get(this);
        if (counting != null) {
            counting.before();
        }
        boolean alive = ExtraGame.frame(keys);
        time++;
        if (counting != null) {
            counting.after(alive);
        }
        watch();
        return alive;
    }

    /** What an attentive player notices in every picture: which way an enemy moves, when it fires, when the crosshair comes and stops. */
    private void watch() {
        aiming = BackShip.aim ? aiming + 1 : Screen.UNKNOWN;
        locked = BackShip.lock ? locked + 1 : Screen.UNKNOWN;
        List<Entity> enemies = EntityManager.Enemy;
        if (seen.length < enemies.size()) {
            int n = enemies.size() + 60;
            lastY = Arrays.copyOf(lastY, n);
            direction = Arrays.copyOf(direction, n);
            since = Arrays.copyOf(since, n);
            burst = Arrays.copyOf(burst, n);
            seen = Arrays.copyOf(seen, n);
        }
        float edge = -Camera.scrollX + WIDTH;
        for (int i = 0; i < enemies.size(); i++) {
            Entity e = enemies.get(i);
            if (e.x >= edge) {
                seen[i] = false;
                continue;
            }
            if (!seen[i]) {
                seen[i] = true;
                direction[i] = 0;
                since[i] = Screen.UNKNOWN;
                burst[i] = 0;
            } else {
                direction[i] = e.y > lastY[i] ? 1 : e.y < lastY[i] ? -1 : direction[i];
                if (since[i] >= 0) {
                    since[i]++;
                }
            }
            lastY[i] = e.y;
        }
        // A new shot starts exactly in the middle of the enemy that fires it.
        List<Projectile> shots = ProjectilesManager.Eprojectiles;
        float middle = edge - 90 + 45 - 10;
        for (int s = shots.size() - 1; s >= 0 && Math.abs(shots.get(s).x - middle) < 1; s--) {
            Projectile p = shots.get(s);
            for (int i = 0; i < enemies.size(); i++) {
                Entity e = enemies.get(i);
                if (seen[i] && e.y + 35 == p.y && Math.abs(e.x + 35 - p.x) < 0.01f) {
                    if (!(e instanceof SniperEnemy)) {
                        since[i] = 0;
                    } else if (since[i] == Screen.UNKNOWN) {
                        since[i] = 0; // the single shot when it arrives
                    } else if (++burst[i] >= 21) {
                        burst[i] = 0;
                        since[i] = 0;
                    }
                    break;
                }
            }
        }
    }

    @Override
    public void look(Screen s) {
        float scroll = Camera.scrollX;
        // xac is only written by the first frame.
        s.x = time == 0 ? 915 : EntityPlayer.xac;
        s.y = EntityManager.entities.get(1).y;
        s.shield = EntityPlayer.shield;
        s.power = EntityPlayer.up;
        s.score = EntityPlayer.score;
        s.time = time;
        s.distance = -scroll;
        s.camera = 10 + Camera.speed / 500;
        s.rocks = s.items = s.enemies = s.bullets = s.beams = s.shots = 0;
        for (int n = 0; n < EntityManager.asteroids.size(); n++) {
            Entity e = EntityManager.asteroids.get(n);
            float x = e.x + scroll;
            if (x >= WIDTH || x + e.w <= 0) {
                continue;
            }
            if (e instanceof PowerDown) {
                item(s, e, x);
            } else if (e.y < Screen.HEIGHT && e.y + e.h > 0 && s.rocks < s.rockX.length) {
                int i = s.rocks++;
                s.rockX[i] = x;
                s.rockY[i] = e.y;
                s.rockSize[i] = e.w;
                s.rockVx[i] = e.xa;
                s.rockVy[i] = e.ya;
                s.rockHits[i] = e.hp;
            }
        }
        for (int i = 0; i < EntityManager.Items.size(); i++) {
            Entity e = EntityManager.Items.get(i);
            float x = e.x + scroll;
            if (x < WIDTH && x + e.w > 0) {
                item(s, e, x);
            }
        }
        for (int n = 0; n < EntityManager.Enemy.size(); n++) {
            Entity e = EntityManager.Enemy.get(n);
            float x = e.x + scroll;
            if (x >= WIDTH || s.enemies == s.enemyX.length) {
                continue;
            }
            int i = s.enemies++;
            s.enemyKind[i] = Peek.kind(e);
            s.enemyX[i] = x;
            s.enemyY[i] = e.y;
            s.enemyDirection[i] = direction[n];
            s.enemyHits[i] = e.hp;
            s.enemySince[i] = since[n];
            s.enemyBurst[i] = burst[n];
        }
        for (Projectile p : new Walk(ProjectilesManager.Eprojectiles)) {
            float x = p.x + scroll;
            if (s.bullets < s.bulletX.length && x < WIDTH && x + p.w > 0) {
                int i = s.bullets++;
                s.bulletX[i] = x;
                s.bulletY[i] = p.y;
                s.bulletVx[i] = p.direction.x * 3;
                s.bulletVy[i] = p.direction.y * 7;
            }
        }
        for (Projectile p : new Walk(ProjectilesManager.BSprojectiles)) {
            float x = p.x + scroll;
            if (s.beams < s.beamX.length) {
                int i = s.beams++;
                // Just fired. The game draws it at the gun (188) for one picture, but flies it from the left edge: BackShipProjectiles.xa starts at 0.
                s.beamX[i] = p.x == 188 ? 0 : x;
                s.beamY[i] = p.y;
                s.beamVx[i] = (int) (p.direction.x * 50);
                s.beamVy[i] = p.direction.y * 50;
            }
        }
        for (Projectile p : new Walk(ProjectilesManager.projectiles)) {
            float x = p.x + scroll;
            if (s.shots < s.shotX.length && x < WIDTH) {
                int i = s.shots++;
                float speed = EntityPlayer.up == 7 ? 70 : 60;
                s.shotX[i] = x;
                s.shotY[i] = p.y;
                s.shotVx[i] = p.direction.x * speed;
                s.shotVy[i] = p.direction.y * speed;
            }
        }
        s.aiming = aiming;
        s.locked = locked;
        s.crossX = aiming >= 0 || locked >= 0 ? EntityPlayer.xl : 0;
        s.crossY = aiming >= 0 || locked >= 0 ? EntityPlayer.yl : 0;
    }

    private static final class Walk implements Iterable<Projectile> {
        private final List<Projectile> list;

        Walk(List<Projectile> list) {
            this.list = list;
        }

        @Override
        public java.util.Iterator<Projectile> iterator() {
            return new java.util.Iterator<>() {
                private int next;

                @Override
                public boolean hasNext() {
                    while (next < list.size() && list.get(next).remove) {
                        next++;
                    }
                    return next < list.size();
                }

                @Override
                public Projectile next() {
                    return list.get(next++);
                }
            };
        }
    }

    private static void item(Screen s, Entity e, float x) {
        if (s.items < s.itemX.length) {
            int i = s.items++;
            s.itemKind[i] = Peek.kind(e);
            s.itemX[i] = x;
            s.itemY[i] = e.y;
            s.itemSize[i] = e.w;
        }
    }

    @Override
    public Object[] save() {
        return copy().save();
    }

    @Override
    public void load(Object[] saved) {
        copy().load(saved);
    }

    @Override
    public void loadSeen(Object[] saved, long salt) {
        copy().loadSeen(saved, salt);
    }

    @Override
    public void loadOther(Object[] saved, long salt) {
        copy().loadOther(saved, salt);
    }

    /** Not a field: the copy holds all fields of this class. */
    private static final class Copies {
        private static final java.util.WeakHashMap<RlGame, Copy> ALL = new java.util.WeakHashMap<>();
    }

    private Copy copy() {
        return Copies.ALL.computeIfAbsent(this, Copy::new);
    }

    @Override
    public void shield(int shields) {
        EntityPlayer.shield = shields;
    }

    @Override
    public void tally(Tally tally) {
        if (tally == null) {
            Counting.ON.remove(this);
        } else {
            Counting.ON.put(this, new Counting(this, tally));
        }
    }

    /** For {@link #tally}. Not a field, as the copies above. Only reads. */
    private static final class Counting {
        private static final java.util.Map<RlGame, Counting> ON = new java.util.IdentityHashMap<>();
        private final RlGame game;
        private final Tally to;
        private Projectile[] shots = new Projectile[0];
        private int count;
        private int shield;
        private final float[] itemX = new float[50];
        private final int[][] item = new int[50][];

        Counting(RlGame game, Tally to) {
            this.game = game;
            this.to = to;
        }

        void before() {
            shield = EntityPlayer.shield;
            shots = ProjectilesManager.Eprojectiles.toArray(shots);
            count = ProjectilesManager.Eprojectiles.size();
            for (int i = 0; i < EntityManager.Items.size(); i++) {
                itemX[i] = EntityManager.Items.get(i).x;
            }
        }

        private boolean touched(Projectile p) {
            return game.beforeX + 67.5f > p.x && game.beforeX + 22.5f < p.x + p.w && game.beforeY + 67.5f > p.y && game.beforeY + 22.5f < p.y + p.h;
        }

        void after(boolean alive) {
            int hits = 0;
            for (int i = 0; i < count; i++) {
                Projectile p = shots[i];
                if (p.remove && touched(p)) {
                    // Lengths of the directions: MachineGunEnemy.java:138, ShotGunEnemy.java:142, SniperEnemy.java:141.
                    double length = Math.hypot(p.direction.x, p.direction.y);
                    to.hits[length < 1.6 ? 1 : length < 2.5 ? 0 : 2]++;
                    hits++;
                }
            }
            for (Projectile p : new Walk(ProjectilesManager.BSprojectiles)) {
                if (touched(p)) {
                    to.hits[3]++;
                    hits++;
                }
            }
            boolean taken = false;
            float edge = -Camera.scrollX + WIDTH;
            for (int i = 0; i < EntityManager.Items.size(); i++) {
                Entity e = EntityManager.Items.get(i);
                int kind = Peek.kind(e);
                if (kind < 7 || kind > 9) {
                    continue;
                }
                if (e.x != itemX[i]) {
                    boolean got = e.initialX == itemX[i];
                    taken |= got;
                    if (item[i] != null) {
                        item[i][7] = got ? 1 : 0;
                        to.items.add(item[i]);
                        item[i] = null;
                    }
                } else if (e.x < edge) {
                    if (item[i] == null) {
                        item[i] = new int[] {kind, game.time, 0, 0, (int) (EntityPlayer.xc + Camera.scrollX), (int) EntityPlayer.yc, (int) e.y, 0};
                    }
                    item[i][2]++;
                    item[i][3] += EntityPlayer.shield < (kind == 7 ? 3 : kind == 8 ? 5 : 7) ? 1 : 0;
                }
            }
            // What the shots and beams do not explain was a rock. (With an item in the same frame it cannot be told and is left out.)
            if (!taken) {
                to.hits[4] += Math.max(0, shield + (alive ? 0 : 1) - EntityPlayer.shield - hits);
            }
        }
    }

    @Override
    public long hash() {
        return Peek.hash();
    }

    @Override
    public boolean dead() {
        return ExtraGame.dead();
    }

    @Override
    public int cause() {
        float distance = EntityPlayer.xc;
        if (EntityManager.entities.get(1).x < -Camera.scrollX + 96 && distance >= 50900) {
            return 0;
        }
        float y = EntityManager.entities.get(1).y;
        if (distance > 50900 && (y < 54 || y > 936)) {
            return 1;
        }
        for (Entity e : EntityManager.asteroids) {
            if (e instanceof Asteroid && e.xo == 5) {
                return 4;
            }
        }
        for (Projectile p : ProjectilesManager.BSprojectiles) {
            if (beforeX + 67.5f > p.x && beforeX + 22.5f < p.x + p.w && beforeY + 67.5f > p.y && beforeY + 22.5f < p.y + p.h) {
                return 2;
            }
        }
        return 3;
    }
}
