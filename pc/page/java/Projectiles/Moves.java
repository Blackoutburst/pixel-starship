package Projectiles;

/** How far a shot flies per frame, from the update() of each kind. A player sees this; the page's bots get it as numbers. */
public final class Moves {
    private Moves() {
    }

    public static float x(Projectile p) {
        return p.direction.x * (p instanceof Bullet ? 3 : p instanceof BackShipProjectiles ? 50 : 60);
    }

    public static float y(Projectile p) {
        return p.direction.y * (p instanceof Bullet ? 7 : p instanceof BackShipProjectiles ? 50 : 60);
    }
}
