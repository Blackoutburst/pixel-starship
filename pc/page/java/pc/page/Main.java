package pc.page;

import Effects.ParticlesManager;
import Entity.BackShip;
import Entity.EntityManager;
import Entity.EntityPlayer;
import Entity.LightButton;
import Entity.Look;
import Entity.Peek;
import Entity.SoundButton;
import Game.Camera;
import Game.Loader;
import Graphics.TextureLoader;
import Projectiles.ProjectilesManager;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.newdawn.slick.Color;
import org.teavm.jso.JSExport;
import pc.Clock;
import pc.ExtraGame;

/** The bridge between the watch page and the game: the rules of ../sim, and the drawing around them in the order of legacy/Game/Update.java. */
public final class Main {
    /** The game's own light settings that only use pictures: four pieces of light.png for each light, or ten large pictures of light2.png. */
    private static final int LOW = 1;
    private static final int MEDIUM = 2;
    /**
     * The light of the page: LOW, what a newly installed game has, or MEDIUM. This line is the only place to change; build.sh reads it too. The third
     * setting, "ultra", is the shader: it cannot be chosen, and it is not in this program at all (LightManager here is the empty one of ../game).
     */
    private static final int LIGHT = LOW;

    private Main() {
    }

    public static void main(String[] args) {
    }

    @JSExport
    public static void start(int seed, int highScore) {
        Canvas.on = false;
        ExtraGame.start(seed);
        // What a player has already seen when a run starts: the menu, where the background is drawn before the first call for sharp pixels.
        TextureLoader.background.sharp = true;
        EntityPlayer.extraHighScore = highScore;
        SoundButton.mute = false;
        LightButton.light = light();
    }

    /**
     * One frame, as {@link ExtraGame#frame}, with these keys held. Without draw everything still happens, but nothing is handed to the page.
     *
     * @return false once the ship is dead
     */
    @JSExport
    public static boolean frame(int keys, boolean draw) {
        Canvas.on = draw;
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

    /** 1 or 2, whatever LIGHT says. The page asks because each needs its own picture. */
    @JSExport
    public static int light() {
        return LIGHT == MEDIUM ? MEDIUM : LOW;
    }

    @JSExport
    public static int score() {
        return EntityPlayer.score;
    }

    @JSExport
    public static int shield() {
        return EntityPlayer.shield;
    }

    @JSExport
    public static int power() {
        return EntityPlayer.up;
    }

    /** How far the picture has moved. */
    @JSExport
    public static float distance() {
        return -Camera.scrollX;
    }

    /** Pixels the picture moves per frame, from 10 to 19. */
    @JSExport
    public static float flight() {
        return 10 + Camera.speed / 500;
    }

    /** The giant ship's red cross: 0 not there, 1 follows the ship, 2 stays where the beams will go. */
    @JSExport
    public static int cross() {
        return BackShip.lock ? 2 : BackShip.aim ? 1 : 0;
    }

    @JSExport
    public static float crossX() {
        return EntityPlayer.xl;
    }

    @JSExport
    public static float crossY() {
        return EntityPlayer.yl;
    }

    /** Collects what can be seen, see {@link Look}. */
    @JSExport
    public static int look() {
        return Look.now();
    }

    @JSExport
    public static float thing(int place) {
        return Look.number(place);
    }

    /** For tests, see {@link Peek#help}. */
    @JSExport
    public static void help(int bits) {
        Peek.help(bits);
    }

    /** The two halves of {@link Peek#hash}, for tests. */
    @JSExport
    public static int hashLow() {
        return (int) Peek.hash();
    }

    @JSExport
    public static int hashHigh() {
        return (int) (Peek.hash() >>> 32);
    }
}
