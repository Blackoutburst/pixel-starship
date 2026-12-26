package rl;

import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.GZIPOutputStream;

/**
 * Makes what the bot page and its tests take from the training version. It belongs to the training's own code, which is not on this branch:
 * README.md, "A better bot", says how to run it. Nothing here is part of the page.
 *
 *   weights OLD.net NEW.net                  the same weights, marked as playing with the enemies' rhythm
 *   looks BOT.net RECORDING.json OUT.gz LOOKS FROM...   plays the recording and writes that many looks in a row from each of these scores on
 *                                            (a FROM below 0 counts back from the end of the run)
 *   run BOT.net SAVE SEED OUT.json           lets the bot play a whole run and writes its keys
 */
public final class PageData {
    private PageData() {
    }

    public static void main(String[] args) throws Exception {
        if (args[0].equals("weights")) {
            Net net = Net.read(Path.of(args[1]));
            net.rhythm = true;
            net.write(Path.of(args[2]));
        } else if (args[0].equals("run")) {
            Bot bot = new NetBot(Net.read(Path.of(args[1])));
            Env env = new Env();
            env.reset(Long.parseLong(args[3]), Saves.named(args[2]), true);
            while (env.step(bot.choose(env.world, env.pending()))) {
            }
            env.recording.write(Path.of(args[4]));
            System.out.println("seed " + args[3] + " score " + env.score());
        } else {
            looks(args);
        }
    }

    private static void looks(String[] args) throws Exception {
        Net net = Net.read(Path.of(args[1]));
        Bot bot = new NetBot(net);
        Recording recording = Recording.read(Path.of(args[2]));
        int count = Integer.parseInt(args[4]);
        Features features = new Features(3, true);
        Damage damage = new Damage(true);
        float[] input = new float[features.size()];
        Env env = new Env();
        env.reset(recording.seed, recording.stat, false);
        int[] actions = recording.keys.stream().flatMapToInt(k -> java.util.stream.IntStream.generate(() -> Env.action(k[0], k[1], k[2])).limit(k[3])).toArray();
        try (PrintWriter out = new PrintWriter(new java.io.OutputStreamWriter(new GZIPOutputStream(Files.newOutputStream(Path.of(args[3]))), StandardCharsets.UTF_8))) {
            int left = 0;
            int before = 0;
            for (int step = 0;; step++) {
                World w = env.world;
                int score = w.score;
                boolean begins = false;
                for (int i = 5; i < args.length; i++) {
                    int from = Integer.parseInt(args[i]);
                    from = from < 0 ? recording.score + from : from;
                    begins |= score >= from && before < from;
                }
                before = score;
                if (begins) {
                    left = count;
                }
                int action = 0;
                // Every tenth choice also outside the written looks: is it still the same bot as in the recording?
                int next = (step + 1) * Env.FRAMES;
                if (left > 0 || step % 10 == 0) {
                    action = bot.choose(w, env.pending());
                    if (next < actions.length - 1 && action != actions[next]) {
                        throw new IllegalStateException("Another choice than in the recording at " + score);
                    }
                }
                if (left > 0) {
                    features.write(w, env.pending(), input);
                    damage.look(w, env.pending());
                    out.println(line(w, begins, env.pending(), input, net.policy.new Pass().forward(input, 0), damage, action));
                    left--;
                }
                if (!env.step(next < actions.length ? actions[next] : 0)) {
                    break;
                }
            }
        }
        if (env.score() != recording.score) {
            throw new IllegalStateException("The recording ended at " + env.score() + ", not " + recording.score);
        }
        System.out.println("score " + env.score());
    }

    private static String line(World w, boolean begins, int pending, float[] input, float[] output, Damage damage, int action) {
        StringBuilder text = new StringBuilder("{\"begins\":" + begins + ",\"screen\":{\"score\":" + w.score + ",\"shipX\":" + w.shipX + ",\"shipY\":" + w.shipY
                + ",\"speed\":" + w.speed + ",\"shield\":" + w.shield + ",\"pickup\":" + (w.pickup ? "[" + w.pickupX + "," + w.pickupY + "]" : "null") + ",\"hazards\":[");
        for (int h = 0; h < w.hazards; h++) {
            text.append(h == 0 ? "[" : ",[").append(w.x[h] + "," + w.y[h] + "," + w.w[h] + "," + w.h[h] + "," + w.vx[h] + "," + w.vy[h] + "," + (w.shot[h] ? 1 : 0) + "]");
        }
        text.append("],\"enemies\":[");
        for (int e = 0; e < w.enemies; e++) {
            text.append(e == 0 ? "[" : ",[").append(w.enemyX[e] + "," + w.enemyY[e] + "," + w.enemyType[e] + "," + w.enemyNext[e] + "," + w.enemyBeam[e] + "," + w.enemyTurn[e] + "]");
        }
        return text.append("]},\"pending\":" + pending / 2 + ",\"soon\":" + java.util.Arrays.toString(damage.soon) + ",\"least\":" + java.util.Arrays.toString(damage.least)
                + ",\"kept\":" + java.util.Arrays.toString(damage.kept) + ",\"input\":" + java.util.Arrays.toString(input) + ",\"output\":" + java.util.Arrays.toString(output)
                + ",\"direction\":" + action / 2 + "}").toString().replace(" ", "").replace(".0,", ",").replace(".0]", "]");
    }
}
