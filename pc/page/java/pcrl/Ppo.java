package pcrl;

/** Stand-in for the training class of the same name, which {@link Bot.NetBot} names in its sampling branch (only used while training, when sharp > 0). The page never samples. */
final class Ppo {
    private Ppo() {
    }

    static int allowed(float[] danger) {
        throw new UnsupportedOperationException("training only");
    }
}
