package pc.browser;

import Entity.EntityPlayer;
import Entity.Peek;
import org.teavm.jso.JSExport;
import pc.ExtraGame;

/** The same game compiled for the browser. This is the whole bridge: numbers in, numbers out. */
public final class Main {
    private static final float[] THINGS = new float[Peek.FIELDS * 4000];

    private Main() {
    }

    public static void main(String[] args) {
    }

    @JSExport
    public static void start(int seed) {
        ExtraGame.start(seed);
    }

    /** See {@link ExtraGame#frame}. */
    @JSExport
    public static boolean frame(int keys) {
        return ExtraGame.frame(keys);
    }

    /** For tests, see {@link Peek#help}. */
    @JSExport
    public static void help(int bits) {
        Peek.help(bits);
    }

    @JSExport
    public static int score() {
        return ExtraGame.score();
    }

    @JSExport
    public static int shield() {
        return EntityPlayer.shield;
    }

    @JSExport
    public static int power() {
        return EntityPlayer.up;
    }

    /** Fills the list of things, see {@link Peek#things}. */
    @JSExport
    public static int look() {
        return Peek.things(THINGS);
    }

    @JSExport
    public static float thing(int number) {
        return THINGS[number];
    }

    /** The two halves of {@link Peek#hash}. */
    @JSExport
    public static int hashLow() {
        return (int) Peek.hash();
    }

    @JSExport
    public static int hashHigh() {
        return (int) (Peek.hash() >>> 32);
    }
}
