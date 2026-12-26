package pc.page;

import org.teavm.jso.JSBody;

/** Everything the game asks of the page's JavaScript: the object `pcPage` that site/js/game.js puts on the window. */
public final class Canvas {
    /** False for a frame nobody will see: it is played and counted, but not drawn. */
    public static boolean on;

    private Canvas() {
    }

    @JSBody(params = {"number", "path"}, script = "pcPage.picture(number, path);")
    public static native void picture(int number, String path);

    /** A rectangle: its four corners on the 1920x1080 screen, two corners in its picture, its colour. */
    @JSBody(params = {"picture", "sharp", "glow", "x0", "y0", "x1", "y1", "x2", "y2", "x3", "y3", "u0", "v0", "u1", "v1", "r", "g", "b", "a"},
            script = "pcPage.quad(picture, sharp, glow, x0, y0, x1, y1, x2, y2, x3, y3, u0, v0, u1, v1, r, g, b, a);")
    public static native void quad(int picture, boolean sharp, boolean glow, float x0, float y0, float x1, float y1, float x2, float y2, float x3,
            float y3, float u0, float v0, float u1, float v1, float r, float g, float b, float a);

    @JSBody(params = "letter", script = "return pcPage.letterWidth(letter);")
    public static native int letterWidth(int letter);

    @JSBody(script = "return pcPage.letterHeight();")
    public static native int letterHeight();

    @JSBody(params = "number", script = "pcPage.sound(number);")
    public static native void sound(int number);
}
