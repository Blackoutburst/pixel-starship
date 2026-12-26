package pc;

/** The time the legacy code gets from System.nanoTime(). */
public final class Clock {
    /**
     * The computer has been on for a day. On Windows and Linux nanoTime counts from about when the computer started, and every timer of the game
     * is a number that grows by 1000 per frame until it passes that count in milliseconds. So the timers count frames, but only on a computer that
     * has been on long enough: with less than 434 seconds the giant ship of Extra cannot fire at all yet.
     */
    public static final long START = 86_400_000_000_000L;
    /** 60 frames per second: the game waits for the screen (DisplayManager.java:39) and has no other frame limit. */
    public static final long FRAME = 1_000_000_000L / 60;

    public static long nanos = START;

    private Clock() {
    }
}
