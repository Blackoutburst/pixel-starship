package pcrl;

/**
 * The game as a bot plays it, as on the mobile game: ten times a second it sees the screen and chooses one of nine directions. The choice starts to work
 * only at the next look, 6 frames later, so it answers to something new after 0.1 to 0.2 seconds. It always fires and never flies slowly.
 */
public final class Env {
    public static final int FRAMES = 6;
    /** Keys of pc.Keys (Keyboard.java). */
    static final int[] KEYS = keys();
    public final Screen screen = new Screen();
    /** The keys of every frame, when asked for: one letter per choice, '0' + direction. */
    public StringBuilder recording;
    /** Called after every frame, when set. Only for {@link Check}. */
    Runnable everyFrame;
    final Sim sim = Sim.create();
    private int pending;
    private boolean alive;
    /** The highest power so far, and the time the piercing shot was last lost (-1 never). */
    public int mostPower;
    public int lostPiercing;

    private static int[] keys() {
        try {
            Class<?> names = Sim.create().getClass().getClassLoader().loadClass("pc.Keys");
            int[] keys = new int[9];
            for (int d = 0; d < 9; d++) {
                keys[d] = names.getField("FIRE").getInt(null) | (Count.dx(d) == 0 ? 0 : names.getField(Count.dx(d) < 0 ? "LEFT" : "RIGHT").getInt(null))
                        | (Count.dy(d) == 0 ? 0 : names.getField(Count.dy(d) < 0 ? "UP" : "DOWN").getInt(null));
            }
            return keys;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    public void reset(long seed) {
        sim.reset(seed);
        begin();
    }

    /** See {@link Sim#late}. Training only. */
    public void late(int distance, int power, int shield, int score, boolean rare, java.util.Random random) {
        sim.late(distance, power, shield, score, rare, random);
        begin();
    }

    /** A moment of a real run: the game and the direction being flown. */
    record Moment(Object[] game, int pending, int time, int distance, int power, int shield) {
    }

    /** Training only. The run goes on as if nothing had happened. */
    Moment moment() {
        Object[] game = sim.save();
        sim.load(game);
        return new Moment(game, pending, screen.time, (int) screen.distance, screen.power, screen.shield);
    }

    /** Training only: from this moment on, with other random numbers. */
    void from(Moment m, long salt) {
        sim.loadOther(m.game, salt);
        begin();
        pending = m.pending;
    }

    private void begin() {
        pending = 4;
        alive = true;
        sim.look(screen);
        mostPower = screen.power;
        lostPiercing = -1;
        if (recording != null) {
            recording.setLength(0);
        }
    }

    /** The direction flown in the next 6 frames, chosen at the last look. */
    public int pending() {
        return pending;
    }

    public boolean step(int direction) {
        int power = screen.power;
        for (int i = 0; i < FRAMES && alive; i++) {
            alive = sim.frame(KEYS[pending]);
            if (everyFrame != null) {
                everyFrame.run();
            }
        }
        if (recording != null) {
            recording.append((char) ('0' + pending));
        }
        pending = direction;
        sim.look(screen);
        mostPower = Math.max(mostPower, screen.power);
        if (power >= 6 && screen.power < 6) {
            lostPiercing = screen.time;
        }
        return alive;
    }

    public int cause() {
        return sim.cause();
    }
}
