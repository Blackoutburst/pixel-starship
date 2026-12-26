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
