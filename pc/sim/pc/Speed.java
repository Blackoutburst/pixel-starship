package pc;

import Entity.EntityPlayer;
import Entity.Peek;

/** Measures frames per second on the calling thread. */
public final class Speed {
    private static int random;

    private static int next(int bound) {
        random = random * 1103515245 + 12345;
        return ((random >>> 16) & 0x7fff) % bound;
    }

    /** Keys of a player who fires all the time and flies about without aim. Changes direction every 15 frames. */
    static int keys(int frame, int before) {
        return frame % 15 == 0 ? next(16) | Keys.FIRE : before;
    }

    public static void main(String[] args) {
        int seconds = args.length > 0 ? Integer.parseInt(args[0]) : 5;
        // Real runs from start to death, with random keys.
        for (int round = 0; round < 3; round++) {
            measure("random keys, start to death", seconds, 0, false, false);
        }
        measure("the same, reading all positions every frame", seconds, 0, false, true);
        measure("late: 30 waves of enemies more, ultimate power, cannot die", seconds, 30000, true, false);
    }

    private static void measure(String name, int seconds, int score, boolean immortal, boolean look) {
        long frames = 0;
        long runs = 0;
        long scores = 0;
        float[] things = new float[6000];
        long begin = System.nanoTime();
        long end = begin + seconds * 1_000_000_000L;
        while (System.nanoTime() < end) {
            ExtraGame.start(++runs);
            random = (int) runs;
            EntityPlayer.score = score;
            int keys = 0;
            int frame = 0;
            do {
                keys = keys(frame, keys);
                if (immortal) {
                    EntityPlayer.shield = 7;
                    EntityPlayer.up = 7;
                    EntityPlayer.dead = false;
                }
                ExtraGame.frame(keys);
                if (look) {
                    Peek.things(things);
                }
                frame++;
            } while ((immortal || !ExtraGame.dead()) && frame < 20000);
            frames += frame;
            scores += ExtraGame.score();
        }
        double time = (System.nanoTime() - begin) / 1e9;
        System.out.printf("%-60s %9.0f frames/s  (%d runs, mean %d frames, mean score %d)%n", name, frames / time, runs, frames / runs, scores / runs);
    }
}
