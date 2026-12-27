package pcrl;

/** Stand-in for the training class of the same name, see {@link Ppo}. */
final class Improve {
    private Improve() {
    }

    static void chances(float[] outputs, int from, float[] chances, int allowed, float sharp) {
        throw new UnsupportedOperationException("training only");
    }

    static int pick(float[] chances, float left) {
        throw new UnsupportedOperationException("training only");
    }
}
