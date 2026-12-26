package Entity;

/**
 * Takes the place of java.util.Random in the legacy code, so that one seed gives one run. The legacy files say "import java.util.*" and
 * "new Random()"; a class in their own package goes before that import, so they need no change.
 *
 * <p>The numbers are java.util.Random's own (same formula, written in its documentation). Only where the seeds come from is different: the
 * original takes them from the clock, here each new generator gets the next one of the run.
 */
public final class Random {
    private static final long MULTIPLIER = 0x5DEECE66DL;
    private static final long MASK = (1L << 48) - 1;

    /** The generator EntityManager keeps for good. It is the first one made: every other belongs to something EntityManager creates. */
    private static Random kept;
    private static long seeds;

    private long state;

    public Random() {
        setSeed(nextSeed());
        if (kept == null) {
            kept = this;
        }
    }

    /** Everything after this depends only on the seed. */
    static void start(long seed) {
        seeds = seed;
        if (kept != null) {
            kept.setSeed(nextSeed());
        }
    }

    /** SplitMix64. */
    private static long nextSeed() {
        long z = seeds += 0x9E3779B97F4A7C15L;
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }

    void setSeed(long seed) {
        state = (seed ^ MULTIPLIER) & MASK;
    }

    private int next31() {
        state = (state * MULTIPLIER + 0xBL) & MASK;
        return (int) (state >>> 17);
    }

    public int nextInt(int bound) {
        int r = next31();
        int m = bound - 1;
        if ((bound & m) == 0) {
            return (int) ((bound * (long) r) >> 31);
        }
        for (int u = r; u - (r = u % bound) + m < 0; u = next31()) {
        }
        return r;
    }
}
