package pcrl;

import java.io.IOException;
import java.nio.file.Path;

/** Chooses a direction (0 to 8: left up, left, left down, up, stay, down, right up, right, right down) from the screen and the choice already made. */
public interface Bot {
    int choose(Screen screen, int pending);

    /**
     * dodge: hand-written and simple, for comparison. planner: hand-written, takes the best way of {@link Count}. A file: a trained network alone;
     * with +rule at the end it may only take directions that are nearly the least dangerous by {@link Count}.
     * "@old" behind any of these: with the look-ahead of round 1, for comparison.
     */
    static Bot named(String name) throws IOException {
        boolean old = name.endsWith("@old");
        if (old) {
            name = name.substring(0, name.length() - 4);
        }
        if (name.equals("dodge")) {
            return new DodgeBot();
        }
        if (name.equals("planner")) {
            Count count = new Count();
            count.old |= old;
            return (screen, pending) -> {
                count.see(screen, pending);
                return leastOf(count.total);
            };
        }
        boolean rule = name.endsWith("+rule");
        NetBot bot = new NetBot(Net.read(Path.of(rule ? name.substring(0, name.length() - 5) : name)), rule);
        bot.features.count.old |= old;
        return bot;
    }

    static int leastOf(float[] costs) {
        int best = 4;
        for (int d = 0; d < 9; d++) {
            if (costs[d] < costs[best]) {
                best = d;
            }
        }
        return best;
    }

    /** The network's most likely direction. */
    final class NetBot implements Bot {
        private static final float NEARLY = 0.5f;
        private final Features features = new Features();
        private final float[] input = new float[Features.SIZE];
        private final Mlp.Pass pass;
        private final boolean rule;

        NetBot(Net net, boolean rule) {
            pass = net.policy.new Pass();
            this.rule = rule;
        }

        @Override
        public int choose(Screen screen, int pending) {
            features.write(screen, pending, input);
            float[] result = pass.forward(input, 0);
            float[] danger = features.count.danger;
            float least = Float.MAX_VALUE;
            for (float d : danger) {
                least = Math.min(least, d);
            }
            int best = -1;
            for (int d = 0; d < 9; d++) {
                if ((!rule || danger[d] <= least + NEARLY) && (best < 0 || result[d] > result[best])) {
                    best = d;
                }
            }
            return best;
        }
    }
}
