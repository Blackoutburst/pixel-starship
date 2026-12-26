package pcrl;

import java.nio.file.Path;

/**
 * Plays the trained bot in Java, with nothing of the page: its own Env and the game of ../../../sim. Prints one line per choice for ../../same.mjs: the
 * direction, and after every tenth choice also a hash of all bits of the network's input. The last line is "end score frames".
 *
 * <p>Choices trained.json seed [choices at most]
 */
public final class Choices {
    public static void main(String[] args) throws Exception {
        String json = java.nio.file.Files.readString(Path.of(args[0]));
        byte[] bytes = java.util.Base64.getDecoder().decode(json.replaceAll("(?s).*\"weights\":\"([^\"]*)\".*", "$1"));
        Net net = new Net(96);
        java.nio.ByteBuffer.wrap(bytes).order(java.nio.ByteOrder.LITTLE_ENDIAN).asFloatBuffer().get(net.policy.weights);
        Bot bot = new Bot.NetBot(net, true);
        int most = args.length > 2 ? Integer.parseInt(args[2]) : Integer.MAX_VALUE;
        Env env = new Env();
        Features features = new Features();
        float[] input = new float[Features.SIZE];
        env.reset(Long.parseLong(args[1]));
        StringBuilder out = new StringBuilder();
        boolean alive = true;
        for (int n = 0; alive && n < most; n++) {
            int direction = bot.choose(env.screen, env.pending());
            out.append(direction);
            if (n % 10 == 0) {
                features.write(env.screen, env.pending(), input);
                int hash = 17;
                for (float value : input) {
                    hash = hash * 31 + Float.floatToIntBits(value);
                }
                out.append(' ').append(hash);
            }
            out.append('\n');
            alive = env.step(direction);
        }
        System.out.print(out.append("end ").append(env.screen.score).append(' ').append(env.screen.time).append('\n'));
    }
}
