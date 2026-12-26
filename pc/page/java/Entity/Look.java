package Entity;

import Game.Camera;
import Projectiles.Moves;
import Projectiles.Projectile;
import Projectiles.ProjectilesManager;
import java.util.List;
import org.lwjgl.opengl.Display;

/** What a player can see now, as numbers for a bot. Holds no rules. */
public final class Look {
    /** Kind (the numbers of {@link Peek}), x, y, width, height, hits left, and how it moves on the screen per frame, sideways and down. */
    public static final int FIELDS = 8;

    private static float[] to = new float[FIELDS * 1024];
    private static int n;

    private Look() {
    }

    /** @return how many numbers {@link #number} has now */
    public static int now() {
        n = 0;
        float flight = EntityPlayer.dead ? 0 : 10 + Camera.speed / 500;
        things(EntityManager.entities, flight);
        things(EntityManager.asteroids, flight);
        things(EntityManager.Enemy, flight);
        things(EntityManager.Items, flight);
        shots(Peek.PLAYER_SHOT, ProjectilesManager.projectiles, flight);
        shots(Peek.ENEMY_SHOT, ProjectilesManager.Eprojectiles, flight);
        shots(Peek.GIANT_SHOT, ProjectilesManager.BSprojectiles, 0);
        return n;
    }

    public static float number(int place) {
        return to[place];
    }

    private static void things(List<Entity> list, float flight) {
        for (int i = 0; i < list.size(); i++) {
            Entity e = list.get(i);
            int kind = Peek.kind(e);
            boolean rock = kind == Peek.ASTEROID;
            // The ship, the giant ship and the enemies stay where they are on the screen; the enemies' way up and down is not given.
            boolean stays = kind == Peek.PLAYER || kind == Peek.GIANT_SHIP || kind == Peek.MACHINE_GUN || kind == Peek.SHOTGUN || kind == Peek.SNIPER;
            // The ship is told to start at 435 and is put into the middle by its first frame. No picture ever shows it at 435.
            float x = kind == Peek.PLAYER && Camera.scrollX == 0 ? (Display.getWidth() - e.w) / 2 : e.x;
            add(kind, x, e.y, e.w, e.h, e.hp, stays ? 0 : rock ? e.xa - flight : -flight, rock ? e.ya : 0);
        }
    }

    private static void shots(int kind, List<Projectile> list, float flight) {
        for (int i = 0; i < list.size(); i++) {
            Projectile p = list.get(i);
            if (!p.remove) {
                // A beam just fired still has the gun's place in the picture instead of its place in the world (BackShip.java:87-98), so it would be far
                // behind. From the next frame on it flies from the left edge (BackShipProjectiles.java: xa starts at 0).
                boolean fired = kind == Peek.GIANT_SHOT && p.x == Peek.giantShip().w - 25;
                add(kind, fired ? -Camera.scrollX : p.x, p.y, p.w, p.h, 0, Moves.x(p) - flight, Moves.y(p));
            }
        }
    }

    private static void add(int kind, float worldX, float y, float w, float h, int hits, float moveX, float moveY) {
        float x = worldX + Camera.scrollX;
        if (x >= Display.getWidth() || x + w <= 0 || y >= Display.getHeight() || y + h <= 0) {
            return;
        }
        if (n + FIELDS > to.length) {
            float[] more = new float[to.length * 2];
            java.lang.System.arraycopy(to, 0, more, 0, n);
            to = more;
        }
        to[n++] = kind;
        to[n++] = x;
        to[n++] = y;
        to[n++] = w;
        to[n++] = h;
        to[n++] = hits;
        to[n++] = moveX;
        to[n++] = moveY;
    }
}
