package Entity;

public final class Reseed {
    private Reseed() {
    }

    public static void start(long seed) {
        Random.start(seed);
    }
}
