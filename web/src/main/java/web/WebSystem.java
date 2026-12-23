package web;

/** The two java.lang.System methods the game uses; see {@link web.build.PlatformCalls}. */
public final class WebSystem {
    /**
     * On Android nanoTime counts from when the phone was switched on. The ship's firing and the wait before the death
     * screen both add 1000 per frame for as long as that clock is ahead of them, so they count frames on any phone that
     * has been on for more than about a minute. A page's clock starts at zero, so give it a day.
     */
    private static final double UPTIME_BEFORE_START_MS = 24 * 60 * 60 * 1000.0;

    private WebSystem() {
    }

    public static long nanoTime() {
        return (long) ((UPTIME_BEFORE_START_MS + Platform.get().now()) * 1000000);
    }

    public static void exit(int status) {
        Platform.get().exit();
    }
}
