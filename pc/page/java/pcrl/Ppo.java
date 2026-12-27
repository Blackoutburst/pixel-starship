package pcrl;

/** Stand-in for the training class of the same name, which {@link Bot.NetBot} names in its sampling branch (used while training, and by the "*8" bots that pick by chance to measure what chance costs, when sharp > 0). The page never samples. */
final class Ppo {
    private Ppo() {
    }

    static int allowed(float[] danger) {
        throw new UnsupportedOperationException("training only");
    }
}
