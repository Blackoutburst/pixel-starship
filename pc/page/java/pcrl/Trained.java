package pcrl;

/**
 * The hand-written bot on the page (untrained.net+rule): a network whose weights are set by hand, with the look-ahead and the rule, played by the very classes it was tested with (../../../rl). Only the weights come
 * from outside. Lies in the package of the bot to reach its network; decides nothing itself.
 */
public final class Trained {
    private static final Screen SCREEN = new Screen();
    private static Net net;
    private static Bot bot;
    private static Features features;
    private static float[] input;

    private Trained() {
    }

    /** @return how many weights {@link #weight} has to give, 0 when the weights are for another input than this one */
    public static int start(int version, int inputs, int hidden, int frames) {
        if (version != Features.VERSION || inputs != Features.SIZE || frames != Env.FRAMES) {
            return 0;
        }
        net = new Net(hidden);
        bot = new Bot.NetBot(net, true);
        return net.policy.weights.length;
    }

    public static void weight(int place, float value) {
        net.policy.weights[place] = value;
    }

    /** What it chooses now, 0 to 8, while the direction "pending" is flown for the next 6 frames. */
    public static int choose(Sim game, int pending) {
        game.look(SCREEN);
        return bot.choose(SCREEN, pending);
    }

    /** For tests: changes with every bit of the numbers the network gets now. */
    public static int inputHash(Sim game, int pending) {
        if (features == null) {
            features = new Features();
            input = new float[Features.SIZE];
        }
        game.look(SCREEN);
        features.write(SCREEN, pending, input);
        int hash = 17;
        for (float value : input) {
            hash = hash * 31 + Float.floatToIntBits(value);
        }
        return hash;
    }
}
