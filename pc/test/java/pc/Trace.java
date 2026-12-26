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
     */
    public static void main(String[] args) throws Exception {
        long seed = Long.parseLong(args[0]);
        int frames = Integer.parseInt(args[1]);
        boolean helped = args.length > 3;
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
                if (ExtraGame.dead() && ++deadFor > 60) {
                    keys = Keys.RESTART;
                    deadFor = 0;
                    restarts++;
                }
                int help = !helped ? 0 : (frame % 40 == 0 ? Peek.FULL_SHIELD : 0) | (frame == 1500 ? Peek.FULL_POWER : 0)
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
