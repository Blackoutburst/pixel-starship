package Entity;

import Game.Camera;
import Projectiles.Projectile;
import Projectiles.ProjectilesManager;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import org.lwjgl.opengl.Display;

/**
 * Speed only: something still beyond the right edge is not compared with every shot. No shot that counts is further right than the edge plus its
 * own width (50): Lazer.java:26, Bullet.java:106 and BackShipProjectiles.java:23 take them out there. Late in a run nearly all enemies are out there.
 *
 * <p>The legacy files stay as they are; they only get lists that know which thing is being updated.
 */
final class Ahead {
    private static final float WIDEST_SHOT = 50;

    /** Whether the thing being updated now is out of reach of all shots. */
    private static boolean outOfReach;

    private Ahead() {
    }

    static void install() {
        EntityManager.asteroids = new Things();
        EntityManager.Enemy = new Things();
        ProjectilesManager.projectiles = new Shots();
        ProjectilesManager.projectilesIA = new Shots();
        ProjectilesManager.BSprojectiles = new Shots();
        outOfReach = false;
    }

    static void remove() {
        EntityManager.asteroids = new ArrayList<>();
        EntityManager.Enemy = new ArrayList<>();
        ProjectilesManager.projectiles = new ArrayList<>();
        ProjectilesManager.projectilesIA = new ArrayList<>();
        ProjectilesManager.BSprojectiles = new ArrayList<>();
        outOfReach = false;
    }

    private static final class Shots extends ArrayList<Projectile> {
        @Override
        public Iterator<Projectile> iterator() {
            return outOfReach || isEmpty() ? Collections.emptyIterator() : super.iterator();
        }
    }

    private static final class Things extends ArrayList<Entity> {
        @Override
        public Iterator<Entity> iterator() {
            return new Walk(this);
        }
    }

    private static final class Walk implements Iterator<Entity> {
        private final List<Entity> list;
        private int next;

        Walk(List<Entity> list) {
            this.list = list;
        }

        @Override
        public boolean hasNext() {
            if (next < list.size()) {
                return true;
            }
            outOfReach = false;
            return false;
        }

        @Override
        public Entity next() {
            Entity e = list.get(next++);
            // An asteroid moves one pixel before it looks for shots. The rest of the 20 is for rounding: that far out a float only holds every
            // 4th pixel, and beyond that (12 hours of flight) everything is compared again.
            outOfReach = e.x > -Camera.scrollX + Display.getWidth() + WIDEST_SHOT + 20 && -Camera.scrollX < 5e7f;
            return e;
        }
    }
}
