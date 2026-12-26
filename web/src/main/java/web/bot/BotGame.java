package web.bot;

import org.teavm.jso.JSObject;

/** What the bot page calls in the game. */
public interface BotGame extends JSObject {
    void start();

    /**
     * A new run, as if the page had just been opened and Play was clicked. The run is then in its first frame. With the
     * same Math.random numbers from here on, and the same keys, it is the same run every time.
     */
    void reset();

    /** One frame of the original game (1/60 second), as in {@link web.Game#tick}. */
    void tick(int right, int down, boolean slow, boolean draw);

    /** Shows the eyes what is on the screen now. */
    void look(Eyes eyes);

    int score();

    int shield();

    /** The ship was hit without a shield. */
    boolean dying();
}
