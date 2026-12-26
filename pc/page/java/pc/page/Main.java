package pc.page;

import Entity.BackShip;
import Entity.EntityManager;
import Entity.EntityPlayer;
import Entity.LightButton;
import Entity.Look;
import Entity.Peek;
import Entity.RlGame;
import Entity.SoundButton;
import Game.Camera;
import Graphics.TextureLoader;
import org.teavm.jso.JSExport;
import pc.ExtraGame;
import pcrl.Trained;

/** The bridge between the watch page and the game: the rules of ../sim, the trained bot of ../rl, and what the page asks for. */
public final class Main {
    /** The game's own light settings that only use pictures: four pieces of light.png for each light, or ten large pictures of light2.png. */
    private static final int LOW = 1;
    private static final int MEDIUM = 2;
    /**
     * The light of the page: LOW, what a newly installed game has, or MEDIUM. This line is the only place to change; build.sh reads it too. The third
     * setting, "ultra", is the shader: it cannot be chosen, and it is not in this program at all (LightManager here is the empty one of ../game).
     */
    private static final int LIGHT = LOW;

    private static final RlGame GAME = new RlGame();

    private Main() {
    }

    public static void main(String[] args) {
    }

    @JSExport
    public static void start(int seed, int highScore) {
        Canvas.on = false;
        GAME.reset(seed);
        // What a player has already seen when a run starts: the menu, where the background is drawn before the first call for sharp pixels.
        TextureLoader.background.sharp = true;
        EntityPlayer.extraHighScore = highScore;
        SoundButton.mute = false;
        LightButton.light = light();
    }

    /**
     * One frame with these keys held. The trained bot's own RlGame plays it and watches it, as in its training: it has to see every frame, also those that
     * are not drawn. The frame itself is {@link ExtraGame#frame} of this folder.
     *
     * @return false once the ship is dead
     */
    @JSExport
    public static boolean frame(int keys, boolean draw) {
        Canvas.on = draw;
        return GAME.frame(keys);
    }

    /** The trained bot, see {@link Trained}: first its weights, then a choice every 6 frames. */
    @JSExport
    public static int botStart(int version, int inputs, int hidden, int frames) {
        return Trained.start(version, inputs, hidden, frames);
    }

    @JSExport
    public static void botWeight(int place, float value) {
        Trained.weight(place, value);
    }

    @JSExport
    public static int botChoose(int pending) {
        return Trained.choose(GAME, pending);
    }

    /** For tests, see {@link Trained#inputHash}. */
    @JSExport
    public static int botInputHash(int pending) {
        return Trained.inputHash(GAME, pending);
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
