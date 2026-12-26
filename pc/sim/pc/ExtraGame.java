package pc;

import Effects.ParticlesManager;
import Entity.EntityManager;
import Entity.EntityPlayer;
import Entity.Peek;
import Game.Camera;
import Graphics.TextureLoader;
import Projectiles.ProjectilesManager;
import org.lwjgl.input.Keyboard;

/**
 * Blackout's old PC game on Extra, one frame at a time and without a window. The rules are the legacy files; this class only does what
 * legacy/Game/Update.java does around them.
 *
 * <p>The legacy game keeps everything in static fields, so there is one game per class loader or browser module.
 */
public final class ExtraGame {
    private ExtraGame() {
    }

    /** Starts a run as if the game was just opened. The same seed and keys always give the same run. */
    public static void start(long seed) {
        if (TextureLoader.player == null) {
            TextureLoader.load();
        }
        Clock.nanos = Clock.START;
        Keyboard.held = 0;
        Peek.freshLaunch(seed);
        ParticlesManager.particles.clear();
        EntityManager.StartExtraGame();
    }

    /**
     * One frame with these {@link Keys} held, in the order of Update.java:14-49.
     *
     * @return false once the ship is dead. The game itself goes on after that: shots still flying can hit and add to the score, and R starts again
     */
    public static boolean frame(int keys) {
        Keyboard.held = keys;
        Clock.nanos += Clock.FRAME;
        Camera.move();
        ProjectilesManager.update();
        ParticlesManager.update();
        EntityManager.update();
        // Drawing belongs to the rules: it counts how long wrecks stay, and the giant ship's aim follows the player there
        // (EntityPlayer.java:514-521). light() changes nothing, so it is left out.
        EntityManager.render();
        Peek.clean();
        return !EntityPlayer.dead;
    }

    public static boolean dead() {
        return EntityPlayer.dead;
    }

    public static int score() {
        return EntityPlayer.score;
    }
}
