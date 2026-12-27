package pcrl;

import java.util.Random;

/** One game without a window. The legacy game is all static fields, so every game lives in its own class loader. */
public interface Sim {
    void reset(long seed);

    /** Training only: goes on as if the run were already this far, see README "Later starts". No result is measured like this. */
    void late(int distance, int power, int shield, int score, boolean rare, Random random);

    /** One frame with these keys of pc.Keys held; also watches the enemies fire. Returns false once the ship is dead. */
    boolean frame(int keys);

    /** Fills in what is on the screen now. The only way a bot gets to know anything. */
    void look(Screen screen);

    boolean dead();

    /** Only for {@link Deaths}: the whole game as it is now. Must be loaded before the game goes on; can be loaded any number of times. */
    Object[] save();

    void load(Object[] saved);

    /** Loads it without what a player cannot know: things not yet in the picture are gone, the random numbers are others. */
    void loadSeen(Object[] saved, long salt);

    /** Training only: the whole game goes on from there, with everything in it, but the random numbers from then on are others. */
    void loadOther(Object[] saved, long salt);

    /** Only for {@link Shields}, to measure what shields are worth: the ship has this many from now on. */
    void shield(int shields);

    /**
     * Only for {@link Shields}: counts from now on what takes and gives shields, or stops (null). Not part of a saved game. Hits by {@link Tally#HITS}; a
     * row for each shield item that has left the picture.
     */
    void tally(Tally tally);

    /** What {@link #tally} counts. */
    final class Tally {
        static final String[] HITS = {"machine_gun", "shotgun", "sniper", "beam", "rock"};
        public final int[] hits = new int[HITS.length];
        /** kind (7 shield, 8 gold, 9 ultimate), frame first seen, frames seen, frames in which it would have helped, ship's x and y and the item's y when first seen, 1 taken. */
        public final java.util.List<int[]> items = new java.util.ArrayList<>();
    }

    /** Differs when anything in the run differs. */
    long hash();

    /** After the death: one of {@link #CAUSES}. */
    int cause();

    String[] CAUSES = {"giant_ship_touched", "edge", "giant_ship_beam", "enemy_shot", "rock"};

    static Sim create() {
        try {
            java.net.URL url = new java.io.File(System.getProperty("pc.game")).toURI().toURL();
            ClassLoader loader = new java.net.URLClassLoader(new java.net.URL[] {url}, Sim.class.getClassLoader());
            return (Sim) loader.loadClass("Entity.RlGame").getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
