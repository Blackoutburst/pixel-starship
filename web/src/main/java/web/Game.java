package web;

import org.teavm.jso.JSObject;

/** What the page calls in the game. */
public interface Game extends JSObject {
    void start();

    /**
     * One frame of the original game (1/60 second).
     *
     * @param draw false when another tick follows before the browser shows a picture
     */
    void tick(int right, int down, boolean slow, boolean draw);

    /** A touch, as an Android MotionEvent action in game coordinates. */
    void touch(int action, float x, float y);

    void escape();

    void restart();

    /** Forgets a held finger or mouse button without clicking or moving anything. */
    void releaseTouch();

    void pageHidden();

    void pageShown();

    /** The game's own values as JSON, for the tests. */
    String state();
}
