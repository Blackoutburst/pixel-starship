package pcrl;

/** A small network: two hidden layers with tanh, linear output. Weights lie in one array, so Adam is one loop. */
public final class Mlp {
    public final int in;
    public final int hidden;
    public final int out;
    public final float[] weights;

    public Mlp(int in, int hidden, int out) {
        this.in = in;
        this.hidden = hidden;
        this.out = out;
        weights = new float[(in + 1) * hidden + (hidden + 1) * hidden + (hidden + 1) * out];
    }

    public void randomize(java.util.Random random, double outputScale) {
        int at = fill(random, 0, in, hidden, 1);
        at = fill(random, at, hidden, hidden, 1);
        fill(random, at, hidden, out, outputScale);
    }

    private int fill(java.util.Random random, int at, int from, int to, double scale) {
        for (int i = 0; i < from * to; i++) {
            weights[at++] = (float) (random.nextGaussian() * scale / Math.sqrt(from));
        }
        return at + to; // biases stay 0
    }

    /** One thread's place to calculate in. */
    public final class Pass {
        private final float[] input = new float[in];
        private final float[] one = new float[hidden];
        private final float[] two = new float[hidden];
        public final float[] result = new float[out];

        public float[] forward(float[] values, int offset) {
            System.arraycopy(values, offset, input, 0, in);
            int at = layer(input, one, 0);
            tanh(one, hidden);
            at = layer(one, two, at);
            tanh(two, hidden);
            layer(two, result, at);
            return result;
        }

        private int layer(float[] from, float[] to, int at) {
            int width = to.length;
            System.arraycopy(weights, at + from.length * width, to, 0, width);
            for (int i = 0; i < from.length; i++) {
                float value = from[i];
                if (value != 0) {
                    int row = at + i * width;
                    for (int j = 0; j < width; j++) {
                        to[j] += value * weights[row + j];
                    }
                }
            }
            return at + (from.length + 1) * width;
        }

    }

    /** Many inputs at once, for learning: one thread's place to calculate in. */
    public final class Batch {
        public final int most;
        public final float[] input;
        private final float[] one;
        private final float[] two;
        public final float[] result;
        public final float[] error;
        private final float[] errorTwo;
        private final float[] errorOne;
        /** The weights between the layers with rows and columns swapped. */
        private final float[] secondTurned = new float[hidden * hidden];
        private final float[] thirdTurned = new float[hidden * out];
        public final float[] gradient = new float[weights.length];
        private final int second = (in + 1) * hidden;
        private final int third = second + (hidden + 1) * hidden;

        public Batch(int most) {
            this.most = most;
            input = new float[most * in];
            one = new float[most * hidden];
            two = new float[most * hidden];
            result = new float[most * out];
            error = new float[most * out];
            errorTwo = new float[most * hidden];
            errorOne = new float[most * hidden];
        }

        /** Before each step: the weights have changed. */
        public void start() {
            java.util.Arrays.fill(gradient, 0);
            turn(second, hidden, hidden, secondTurned);
            turn(third, hidden, out, thirdTurned);
        }

        private void turn(int at, int from, int width, float[] turned) {
            for (int i = 0; i < from; i++) {
                for (int j = 0; j < width; j++) {
                    turned[j * from + i] = weights[at + i * width + j];
                }
            }
        }

        public void forward(int n) {
            layer(input, in, one, hidden, 0, n);
            tanh(one, n * hidden);
            layer(one, hidden, two, hidden, second, n);
            tanh(two, n * hidden);
            layer(two, hidden, result, out, third, n);
        }

        private void layer(float[] from, int size, float[] to, int width, int at, int n) {
            for (int b = 0; b < n; b++) {
                System.arraycopy(weights, at + size * width, to, b * width, width);
            }
            multiply(from, size, 1, weights, at, to, 0, n, size, width);
        }

        /** Adds the gradient for the last forward pass, from {@link #error}. */
        public void backward(int n) {
            slopes(two, error, out, third, n);
            back(error, out, thirdTurned, two, errorTwo, n);
            slopes(one, errorTwo, hidden, second, n);
            back(errorTwo, hidden, secondTurned, one, errorOne, n);
            slopes(input, errorOne, hidden, 0, n);
        }

        private void back(float[] of, int width, float[] turned, float[] values, float[] to, int n) {
            java.util.Arrays.fill(to, 0, n * hidden, 0);
            multiply(of, width, 1, turned, 0, to, 0, n, width, hidden);
            for (int i = 0; i < n * hidden; i++) {
                to[i] *= 1 - values[i] * values[i];
            }
        }

        private void slopes(float[] from, float[] of, int width, int at, int n) {
            int size = from == input ? in : hidden;
            multiply(from, 1, size, of, 0, gradient, at, size, n, width);
            int bias = at + size * width;
            for (int b = 0; b < n; b++) {
                for (int j = 0; j < width; j++) {
                    gradient[bias + j] += of[b * width + j];
                }
            }
        }
    }

    /** c (rows x width) += a (rows x middle, with these strides) times b (middle x width). Four rows of b at a time. */
    private static void multiply(float[] a, int rowStep, int columnStep, float[] b, int bAt, float[] c, int cAt,
            int rows, int middle, int width) {
        int k = 0;
        for (; k + 3 < middle; k += 4) {
            for (int r = 0; r < rows; r++) {
                int at = r * rowStep + k * columnStep;
                float a0 = a[at];
                float a1 = a[at + columnStep];
                float a2 = a[at + 2 * columnStep];
                float a3 = a[at + 3 * columnStep];
                if (a0 != 0 || a1 != 0 || a2 != 0 || a3 != 0) {
                    addFour(a0, a1, a2, a3, b, bAt + k * width, c, cAt + r * width, width);
                }
            }
        }
        for (; k < middle; k++) {
            for (int r = 0; r < rows; r++) {
                addFour(a[r * rowStep + k * columnStep], 0, 0, 0, b, bAt + k * width, c, cAt + r * width, width);
            }
        }
    }

    private static void addFour(float a0, float a1, float a2, float a3, float[] b, int at, float[] c, int to, int width) {
        if (a1 == 0 && a2 == 0 && a3 == 0) {
            for (int j = 0; j < width; j++) {
                c[to + j] += a0 * b[at + j];
            }
            return;
        }
        int at1 = at + width;
        int at2 = at1 + width;
        int at3 = at2 + width;
        for (int j = 0; j < width; j++) {
            c[to + j] += a0 * b[at + j] + a1 * b[at1 + j] + a2 * b[at2 + j] + a3 * b[at3 + j];
        }
    }

    private static void tanh(float[] values, int n) {
        for (int i = 0; i < n; i++) {
            values[i] = tanh(values[i]);
        }
    }

    /** Close to tanh and much faster than Math.tanh; its slope is close enough to 1 - tanh². */
    private static float tanh(float x) {
        if (x > 4.97f) {
            return 1;
        }
        if (x < -4.97f) {
            return -1;
        }
        float s = x * x;
        return x * (135135 + s * (17325 + s * (378 + s))) / (135135 + s * (62370 + s * (3150 + s * 28)));
    }
}
