package pc;

import Effects.ParticlesManager;
import Entity.EntityManager;
import Entity.EntityPlayer;
import Entity.Peek;
import Game.Camera;
import Game.Loader;
import Graphics.TextureLoader;
import Projectiles.ProjectilesManager;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.newdawn.slick.Color;
import pc.page.Canvas;

/** Stands in for ../sim/pc/ExtraGame.java: the same rules, with the drawing around them in the order of legacy/Game/Update.java. */
public final class ExtraGame {
    private ExtraGame() {
    }

    /** As in ../sim. */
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
     * One frame, as in ../sim, with these keys held. Without Canvas.on everything still happens, but nothing is handed to the page.
     *
     * @return false once the ship is dead
     */
    public static boolean frame(int keys) {
        boolean draw = Canvas.on;
        Keyboard.held = keys;
        Clock.nanos += Clock.FRAME;
        Camera.move();
        ProjectilesManager.update();
        ParticlesManager.update();
        Game.Text.later = true;
        EntityManager.update();
        Game.Text.later = false;
        GL11.newPicture();
        Camera.background();
        if (draw) {
            ParticlesManager.render();
            ProjectilesManager.render();
        }
        EntityManager.render();
        if (draw) {
            ProjectilesManager.light();
            EntityManager.light();
            numbers();
            Loader.text.drawWaiting();
        }
        Peek.clean();
        return !EntityPlayer.dead;
    }

    /** Update.java:88-99. */
    private static void numbers() {
        right("High Score : " + EntityPlayer.extraHighScore, 0);
        right("Score : " + EntityPlayer.score, 25);
        right("Power : " + (EntityPlayer.up <= 5 ? String.valueOf(EntityPlayer.up) : EntityPlayer.up == 6 ? "Gold" : "Ultimate"), 50);
    }

    private static void right(String text, float y) {
        Loader.text.drawString(Display.getWidth() - Loader.text.getWidth(text) - Camera.scrollX, y, text, Color.cyan);
    }

    public static boolean dead() {
        return EntityPlayer.dead;
    }

    public static int score() {
        return EntityPlayer.score;
    }
}
