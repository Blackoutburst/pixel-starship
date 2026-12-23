package web;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSByRef;
import org.teavm.jso.JSObject;

/** What the page (src/main/webapp/js) does for the game. */
public abstract class Platform implements JSObject {
    @JSBody(script = "return window.pixelStarshipPlatform;")
    public static native Platform get();

    /** Hands the game to the page, which calls {@link Game#start()} once the pictures are loaded. */
    public abstract void run(Game game, String pictures);

    public abstract void exit();

    public abstract double now();

    // Saved data. readFile gives null when there is no such file.
    public abstract String readFile(String name);

    public abstract void writeFile(String name, String content);

    // Pictures and drawing. All pictures are in one texture.
    public static final int WIDTH = 0;
    public static final int HEIGHT = 1;
    public static final int LEFT = 2;
    public static final int TOP = 3;
    public static final int RIGHT = 4;
    public static final int BOTTOM = 5;

    /** One of the values above: the picture's size in pixels, and its edges in the texture (0 to 1). */
    public abstract double picture(String name, int part);

    public abstract void clear(float red, float green, float blue);

    /** Draws quads of 4 corners, each corner being x, y, u, v, red, green, blue, alpha. */
    public abstract void drawQuads(int blendSource, int blendDestination, @JSByRef float[] corners, int quads);

    // Music.
    public abstract void playTrack(String name);

    public abstract void pauseTrack(String name);

    public abstract void seekTrack(String name, double seconds);
}
