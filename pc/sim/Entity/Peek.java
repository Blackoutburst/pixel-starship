package Entity;

import Effects.ParticlesManager;
import Game.Camera;
import Projectiles.Projectile;
import Projectiles.ProjectilesManager;
import java.util.List;

/** Reaches what only the package Entity may see. Holds no rules. */
public final class Peek {
    /** Numbers per thing in {@link #things}. */
    public static final int FIELDS = 6;

    // The kinds of things, the first number of each in things().
    public static final int ASTEROID = 0;
    public static final int MACHINE_GUN = 1;
    public static final int SHOTGUN = 2;
    public static final int SNIPER = 3;
    public static final int POWER_UP = 4;
    public static final int GOLD_POWER = 5;
    public static final int ULTIMATE_POWER = 6;
    public static final int SHIELD = 7;
    public static final int GOLD_SHIELD = 8;
    public static final int ULTIMATE_SHIELD = 9;
    public static final int POINT = 10;
    public static final int X_POINT = 11;
    public static final int POWER_DOWN = 12;
    public static final int PLAYER = 13;
    public static final int GIANT_SHIP = 14;
    public static final int PLAYER_SHOT = 15;
    public static final int ENEMY_SHOT = 16;
    public static final int GIANT_SHOT = 17;

    /** The two changes for speed, {@link Ahead} and {@link #clean}. A test turns them off to show that the runs stay the same. */
    public static boolean fast = true;

    private Peek() {
    }

    /** Puts back everything a run leaves behind that EntityManager.reset() forgets, as when the game is opened. */
    public static void freshLaunch(long seed) {
        if (fast) {
            Ahead.install();
        } else {
            Ahead.remove();
        }
        MoreShips.reset();
        EntityPlayer.extraHighScore = 0;
        EntityPlayer.highScore = 0;
        EntityPlayer.xc = 0;
        EntityPlayer.yc = 0;
        EntityPlayer.wc = 0;
        EntityPlayer.hc = 0;
        EntityPlayer.xac = 0;
        EntityPlayer.xl = 0;
        EntityPlayer.yl = 0;
        EntityPlayer.alpha = 0;
        BackShip.shoot = false;
        ExtraPlayButton.unlocked = true;
        // Without sound nothing in the rules changes: the switch only decides whether a sound is played.
        SoundButton.mute = true;
        SongButton.mute = true;
        EntityManager.reset();
        Random.start(seed);
    }

    /**
     * Speed only. The original takes at most one finished shot per frame out of each list, so with the ultimate power thousands stay behind.
     * Finished shots are skipped everywhere, so the run is the same without them. The same for the smoke behind the ship.
     */
    static void cleanList(List<Projectile> list) {
        for (int i = list.size() - 1; i >= 0; i--) {
            if (list.get(i).remove) {
                list.remove(i);
            }
        }
    }

    public static void clean() {
        if (!fast) {
            return;
        }
        cleanList(ProjectilesManager.projectiles);
        cleanList(ProjectilesManager.Eprojectiles);
        cleanList(ProjectilesManager.BSprojectiles);
    }

    /** For tests, so that a run also gets to what only a very good player sees. Bits next to those of the keys: */
    public static final int FULL_SHIELD = 128;
    public static final int FULL_POWER = 256;
    public static final int MORE_SCORE = 512;

    public static void help(int bits) {
        if ((bits & FULL_SHIELD) != 0) {
            EntityPlayer.shield = 7;
        }
        if ((bits & FULL_POWER) != 0) {
            EntityPlayer.up = 7;
        }
        if ((bits & MORE_SCORE) != 0) {
            EntityPlayer.score += 5000;
        }
    }

    public static BackShip giantShip() {
        return (BackShip) EntityManager.entities.get(0);
    }

    public static EntityPlayer player() {
        return (EntityPlayer) EntityManager.entities.get(1);
    }

    /** All asteroids, enemies and items in the order the game updates them. */
    private static void addAll(Out out, List<Entity> list) {
        for (int i = 0; i < list.size(); i++) {
            Entity e = list.get(i);
            out.add(kind(e), e.x, e.y, e.w, e.h, e.hp);
        }
    }

    private static void addShots(Out out, int kind, List<Projectile> list) {
        for (int i = 0; i < list.size(); i++) {
            Projectile p = list.get(i);
            if (!p.remove) {
                out.add(kind, p.x, p.y, p.w, p.h, 0);
            }
        }
    }

    private static final class Out {
        float[] to;
        int n;

        void add(int kind, float x, float y, float w, float h, int hp) {
            if (n + FIELDS <= to.length) {
                to[n] = kind;
                to[n + 1] = x + Camera.scrollX;
                to[n + 2] = y;
                to[n + 3] = w;
                to[n + 4] = h;
                to[n + 5] = hp;
            }
            n += FIELDS;
        }
    }

    /**
     * Everything there is, also what is not on the screen yet: kind, x on the screen, y, width, height, hits left.
     *
     * @return how many numbers there are, also when they do not all fit
     */
    public static int things(float[] to) {
        Out out = new Out();
        out.to = to;
        addAll(out, EntityManager.entities);
        addAll(out, EntityManager.asteroids);
        addAll(out, EntityManager.Enemy);
        addAll(out, EntityManager.Items);
        addShots(out, PLAYER_SHOT, ProjectilesManager.projectiles);
        addShots(out, ENEMY_SHOT, ProjectilesManager.Eprojectiles);
        addShots(out, GIANT_SHOT, ProjectilesManager.BSprojectiles);
        return out.n;
    }

    public static int kind(Entity e) {
        if (e instanceof Asteroid) return ASTEROID;
        if (e instanceof MachineGunEnemy) return MACHINE_GUN;
        if (e instanceof ShotGunEnemy) return SHOTGUN;
        if (e instanceof SniperEnemy) return SNIPER;
        if (e instanceof PowerUp) return POWER_UP;
        if (e instanceof GoldPower) return GOLD_POWER;
        if (e instanceof UltimatePower) return ULTIMATE_POWER;
        if (e instanceof Shield) return SHIELD;
        if (e instanceof GoldShield) return GOLD_SHIELD;
        if (e instanceof UltimateShield) return ULTIMATE_SHIELD;
        if (e instanceof Point) return POINT;
        if (e instanceof XPoint) return X_POINT;
        if (e instanceof PowerDown) return POWER_DOWN;
        if (e instanceof EntityPlayer) return PLAYER;
        if (e instanceof BackShip) return GIANT_SHIP;
        throw new IllegalArgumentException(e.getClass().getName());
    }

    /** Changes with every difference in the run: positions to the last bit, hits, sprites, score, shields. */
    public static long hash() {
        long h = 17;
        for (List<Entity> list : List.of(EntityManager.entities, EntityManager.asteroids, EntityManager.Enemy, EntityManager.Items)) {
            for (int i = 0; i < list.size(); i++) {
                Entity e = list.get(i);
                h = mix(mix(mix(h, bits(e.x)), bits(e.y)), e.hp * 64 + e.xo * 8 + e.yo);
                h = mix(mix(mix(h, bits(e.initialX)), bits(e.initialY)), e.timer * 4 + (e.dead ? 1 : 0));
            }
            h = mix(h, list.size());
        }
        for (List<Projectile> list : List.of(ProjectilesManager.projectiles, ProjectilesManager.Eprojectiles, ProjectilesManager.BSprojectiles)) {
            int alive = 0;
            for (int i = 0; i < list.size(); i++) {
                Projectile p = list.get(i);
                if (!p.remove) {
                    h = mix(mix(h, bits(p.x)), bits(p.y));
                    alive++;
                }
            }
            h = mix(h, alive);
        }
        h = mix(mix(h, bits(Camera.scrollX)), bits(Camera.speed));
        h = mix(mix(mix(h, EntityPlayer.score), EntityPlayer.shield), EntityPlayer.up);
        return mix(mix(mix(h, EntityPlayer.xl), EntityPlayer.yl), EntityPlayer.dead ? 1 : 0);
    }

    private static int bits(float value) {
        return Float.floatToIntBits(value);
    }

    private static long mix(long h, int value) {
        h = (h ^ value) * 0x9E3779B97F4A7C15L;
        return h ^ (h >>> 29);
    }
}
