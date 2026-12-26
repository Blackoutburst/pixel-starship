package pc;

import Entity.EntityPlayer;
import Entity.Peek;
import java.io.PrintWriter;

/**
 * Plays a run with the dodge bot and writes it down: the seed, then "keys hash" for every frame (the first line after the seed is the start).
 * The original and the browser play the same keys and must give the same hashes.
 */
public final class Trace {
    private Trace() {
    }

    /**
     * seed, frames, file, and "helped" for a run that gets shields and power for nothing. Runs that end are started again with R, as a player does.
     * "still" instead of "helped": the ship gets shields, but does not dodge. It stands on the left, where the first burst of the giant ship misses the
     * spot it is aimed at, and then in the middle, where the second hits.
     */
    public static void main(String[] args) throws Exception {
        long seed = Long.parseLong(args[0]);
        int frames = Integer.parseInt(args[1]);
        boolean helped = args.length > 3;
        boolean still = helped && args[3].equals("still");
        DodgeBot bot = new DodgeBot();
        ExtraGame.start(seed);
        int restarts = 0;
        int best = 0;
        int highestPower = 0;
        try (PrintWriter out = new PrintWriter(args[2], "UTF-8")) {
            out.println(seed);
            out.println("0 " + Long.toHexString(Peek.hash()));
            int keys = 0;
            int deadFor = 0;
            for (int frame = 0; frame < frames; frame++) {
                if (frame % 4 == 0) {
                    keys = bot.keys();
                }
                if (still) {
                    keys = frame < 30 ? Keys.LEFT | Keys.UP : frame < 61 ? Keys.LEFT : frame >= 4140 && frame < 4201 ? Keys.RIGHT : 0;
                }
                if (ExtraGame.dead() && ++deadFor > 60) {
                    keys = Keys.RESTART;
                    deadFor = 0;
                    restarts++;
                }
                int help = !helped ? 0 : still ? Peek.FULL_SHIELD : Peek.FULL_SHIELD | (frame == 1500 ? Peek.FULL_POWER : 0)
                        | (frame > 0 && frame % 4000 == 0 && frame < 24000 ? Peek.MORE_SCORE : 0);
                Peek.help(help);
                ExtraGame.frame(keys);
                best = Math.max(best, (int) EntityPlayer.xc);
                highestPower = Math.max(highestPower, EntityPlayer.up);
                out.println((keys | help) + " " + Long.toHexString(Peek.hash()));
            }
        }
        System.out.println("seed " + seed + ": " + frames + " frames, " + restarts + " restarts, furthest x " + best + ", highest power " + highestPower
                + ", last score " + ExtraGame.score());
    }
}
