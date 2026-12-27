package pcrl;

import java.io.IOException;
import java.nio.file.Path;

/** Chooses a direction (0 to 8: left up, left, left down, up, stay, down, right up, right, right down) from the screen and the choice already made. */
public interface Bot {
    int choose(Screen screen, int pending);

    /**
     * dodge: hand-written and simple, for comparison. planner: hand-written, takes the best way of {@link Count}. A file: a trained network alone;
     * with +rule at the end it may only take directions that are nearly the least dangerous by {@link Count}.
     * "*8" behind a file or +rule: picks by chance as in training, with the outputs times 8 ({@link Improve}); only to measure what chance costs.
     * "@old" behind any of these: with the look-ahead of round 1, "@round2": with that of round 2 (the bot online), see {@link Count#version}.
     * "~sniper=0.1~shield=2" behind the name (before the "@"): the look-ahead with other settings, see {@link Count#set}.
     */
    static Bot named(String name) throws IOException {
        int version = name.endsWith("@old") ? 1 : name.endsWith("@round2") ? 2 : Count.versionForAll;
        name = name.replaceFirst("@(old|round2)$", "");
        String[] settings = name.split("~");
        name = settings[0];
        if (name.equals("dodge")) {
            return new DodgeBot();
        }
        if (name.equals("planner")) {
            Count count = new Count();
            count.version = version;
            set(count, settings);
            return (screen, pending) -> {
                count.see(screen, pending);
                return leastOf(count.total);
            };
        }
        float sharp = 0;
        if (name.contains("*")) {
            sharp = Float.parseFloat(name.substring(name.indexOf('*') + 1));
            name = name.substring(0, name.indexOf('*'));
        }
        boolean rule = name.endsWith("+rule");
        NetBot bot = new NetBot(Net.read(Path.of(rule ? name.substring(0, name.length() - 5) : name)), rule);
        bot.features.count.version = version;
        set(bot.features.count, settings);
        bot.sharp = sharp;
        return bot;
    }

    private static void set(Count count, String[] settings) {
        for (int i = 1; i < settings.length; i++) {
            String[] v = settings[i].split("=");
            count.set(v[0], Float.parseFloat(v[1]));
        }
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

    /** The rule: only directions whose danger is at most this. */
    static float mostDanger(float[] danger) {
        float least = Float.MAX_VALUE;
        for (float d : danger) {
            least = Math.min(least, d);
        }
        return least + NetBot.NEARLY;
    }

    /** The network's most likely direction. */
    final class NetBot implements Bot {
        static final float NEARLY = 0.5f;
        private final Features features = new Features();
        private final float[] input = new float[Features.SIZE];
        private final Mlp.Pass pass;
        private final boolean rule;
        /** Not 0: directions are picked by their chances, with the outputs times this. */
        float sharp;
        private final java.util.Random random = new java.util.Random(7);

        NetBot(Net net, boolean rule) {
            pass = net.policy.new Pass();
            this.rule = rule;
        }

        @Override
        public int choose(Screen screen, int pending) {
            features.write(screen, pending, input);
            float[] result = pass.forward(input, 0);
            float[] danger = features.count.danger;
            float most = mostDanger(danger);
            if (sharp > 0) {
                int allowed = rule ? Ppo.allowed(danger) : 511;
                float[] chances = new float[9];
                Improve.chances(result, 0, chances, allowed, sharp);
                return Improve.pick(chances, random.nextFloat());
            }
            int best = -1;
            for (int d = 0; d < 9; d++) {
                if ((!rule || danger[d] <= most) && (best < 0 || result[d] > result[best])) {
                    best = d;
                }
            }
            return best;
        }
    }
}
