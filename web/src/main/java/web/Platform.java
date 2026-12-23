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

    // Pictures and drawing.
    public abstract int imageWidth(String name);

    public abstract int imageHeight(String name);

    public abstract int createTexture();

    public abstract void uploadTexture(int texture, String image);

    public abstract void setTextureFilter(int texture, boolean smooth);

    public abstract void clear(float red, float green, float blue);

    /** Draws quads of 4 corners, each corner being x, y, u, v, red, green, blue, alpha. */
    public abstract void drawQuads(int texture, int blendSource, int blendDestination, @JSByRef float[] corners, int quads);

    // Music.
    public abstract void playTrack(String name);

    public abstract void pauseTrack(String name);

    public abstract void seekTrack(String name, double seconds);
}
