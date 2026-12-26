package pcrl;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.file.*;

/** The trained bot: one network for the direction, one that guesses the value (only for training). */
public final class Net {
    public final Mlp policy;
    public final Mlp value;

    public Net(int hidden) {
        policy = new Mlp(Features.SIZE, hidden, 9);
        value = new Mlp(Features.SIZE, hidden, 1);
    }

    /** Big-endian, as DataOutputStream: "PCRL", input version, inputs, hidden, 9, then the weights of the policy, then of the value. */
    public void write(Path file) throws IOException {
        Path fresh = file.resolveSibling(file.getFileName() + ".tmp");
        try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(fresh)))) {
            out.writeBytes("PCRL");
            for (int n : new int[] {Features.VERSION, policy.in, policy.hidden, policy.out}) {
                out.writeInt(n);
            }
            for (Mlp part : new Mlp[] {policy, value}) {
                for (float weight : part.weights) {
                    out.writeFloat(weight);
                }
            }
        }
        Files.move(fresh, file, StandardCopyOption.REPLACE_EXISTING);
    }

    public static Net read(Path file) throws IOException {
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(Files.newInputStream(file)))) {
            if (in.readInt() != 0x5043524c || in.readInt() != Features.VERSION || in.readInt() != Features.SIZE) {
                throw new IOException(file + " was trained with another input");
            }
            Net net = new Net(in.readInt());
            in.readInt();
            for (Mlp part : new Mlp[] {net.policy, net.value}) {
                for (int i = 0; i < part.weights.length; i++) {
                    part.weights[i] = in.readFloat();
                }
            }
            return net;
        }
    }

    /** For the browser page, see README "File format". */
    public void json(Path file) throws IOException {
        ByteBuffer bytes = ByteBuffer.allocate(policy.weights.length * 4).order(java.nio.ByteOrder.LITTLE_ENDIAN);
        for (float weight : policy.weights) {
            bytes.putFloat(weight);
        }
        Files.writeString(file, "{\"format\":\"pc-extra-bot\",\"input\":" + Features.VERSION + ",\"frames\":" + Env.FRAMES + ",\"sizes\":[" + policy.in + ","
                + policy.hidden + "," + policy.hidden + ",9],\"weights\":\"" + java.util.Base64.getEncoder().encodeToString(bytes.array()) + "\"," + example() + "}\n");
    }

    /** One real screen's input and what the network must answer, to test another implementation. */
    private String example() {
        Env env = new Env();
        env.reset(1);
        Features features = new Features();
        float[] input = new float[Features.SIZE];
        for (int i = 0; i < 60; i++) {
            features.count.see(env.screen, env.pending());
            env.step(Bot.leastOf(features.count.total));
        }
        features.write(env.screen, env.pending(), input);
        return "\"example\":{\"input\":" + java.util.Arrays.toString(input) + ",\"output\":" + java.util.Arrays.toString(policy.new Pass().forward(input, 0)) + "}";
    }
}
