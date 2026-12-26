package pc;

import Entity.Peek;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Plays the keys of traces in the simulation and compares every frame. For traces the watch page made (page/tools/trace.mjs). */
public final class Replay {
    private Replay() {
    }

    public static void main(String[] args) throws Exception {
        for (String file : args) {
            List<String> lines = Files.readAllLines(Path.of(file));
            ExtraGame.start(Long.parseLong(lines.get(0)));
            boolean alive = true;
            for (int i = 1; i < lines.size(); i++) {
                String[] line = lines.get(i).split(" ");
                if (i > 1) {
                    Peek.help(Integer.parseInt(line[0]));
                    alive = ExtraGame.frame(Integer.parseInt(line[0]));
                }
                if (!Long.toHexString(Peek.hash()).equals(line[1])) {
                    throw new IllegalStateException(file + ": frame " + (i - 1) + " differs");
                }
            }
            System.out.println(file + ": same as the simulation after every one of " + (lines.size() - 2) + " frames, score " + ExtraGame.score()
                    + (alive ? "" : ", dead in the last one"));
        }
    }
}
