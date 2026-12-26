package ref;

import Entity.EntityManager;
import Entity.EntityPlayer;
import Entity.Peek;
import Entity.Reseed;
import Game.Init;
import Game.MenuKeyboard;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.lwjgl.opengl.Display;
import pc.Clock;

/**
 * Runs Blackout's whole program: his Init, menu, main loop, window, OpenGL drawing and high score file, with the real LWJGL and Slick from
 * legacy/libs. Only the keys, the clock and the seeds are ours. Plays the runs of a trace (see pc.Trace) and compares after every frame.
 */
public final class Original {
    private static final class Finished extends Error {
    }

    private static List<String> lines;
    private static int line;
    private static int held;
    private static int frames;
    private static int menuCalls;

    public static void main(String[] args) throws Exception {
        Path folder = Path.of("").toAbsolutePath();
        lines = Files.readAllLines(Path.of(args[0]));
        // Sound off, light effects off unless asked for, Extra unlocked: the file as HighScore.java and EntityPlayer.save() know it.
        Files.write(folder.resolve("HighScore"), List.of("0", "true", "0", "true", "true", "EN", System.getProperty("light", "0")));
        long begin = System.nanoTime();
        Thread main = Thread.currentThread();
        Thread watch = new Thread(() -> watch(main));
        watch.setDaemon(true);
        watch.start();
        try {
            Init.init();
        } catch (Finished e) {
            System.out.printf("same as the original after every one of %d frames, score %d, window %dx%d, %.0f s%n", frames, EntityPlayer.score,
                    Display.getWidth(), Display.getHeight(), (System.nanoTime() - begin) / 1e9);
            System.exit(0);
        } catch (Throwable e) {
            e.printStackTrace();
        }
        System.exit(1);
    }

    /**
     * Ends the program when nothing happens any more, instead of waiting for ever. A busy computer is not a stuck program: opening the window
     * alone can take more than 8 seconds there. So the wait is long; it costs nothing unless the program is really stuck.
     */
    private static void watch(Thread main) {
        long wait = 1000L * Integer.parseInt(System.getenv().getOrDefault("STALL", "180"));
        for (int before = -1; frames != before; ) {
            before = frames;
            try {
                Thread.sleep(wait);
            } catch (InterruptedException e) {
                return;
            }
        }
        System.out.println("Stuck: no new frame in " + wait / 1000 + " s, frame " + frames + ", in the menu " + EntityManager.InMenu + ", at button " + MenuKeyboard.position + ", calls " + menuCalls);
        for (StackTraceElement at : main.getStackTrace()) {
            System.out.println("    " + at);
        }
        Runtime.getRuntime().halt(1);
    }

    /** Menu: down twice, then Enter. Later: the keys of the trace. */
    public static boolean isKeyDown(int key) {
        if (EntityManager.InMenu) {
            if (key == 208) { // asked for twice in every frame of the menu
                int frame = menuCalls++ / 2;
                return MenuKeyboard.position < 2 && frame % 2 == 1;
            }
            if (key == 28 && MenuKeyboard.position == 2 && (menuCalls - 1) / 2 % 2 == 1) {
                // Extra starts right after this.
                Reseed.start(Long.parseLong(lines.get(0)));
                Clock.nanos = Clock.START;
                return true;
            }
            return false;
        }
        switch (key) {
            case 17:
                return (held & 1) != 0;
            case 31:
                return (held & 2) != 0;
            case 30:
                return (held & 4) != 0;
            case 32:
                return (held & 8) != 0;
            case 42:
                return (held & 16) != 0;
            case 54:
                return (held & 32) != 0;
            case 19:
                return (held & 64) != 0;
            default:
                return false;
        }
    }

    private static boolean wanted(int frame) {
        return ("," + System.getProperty("shots", "") + ",").contains("," + frame + ",");
    }

    /** With -Dshots, only those frames are painted whole; of the others only one pixel, because software drawing is slow. Every call stays the same. */
    private static void paint(boolean whole) {
        if (System.getProperty("shots") == null) {
            return;
        }
        org.lwjgl.opengl.GL11.glScissor(0, 0, 1, 1);
        if (whole) {
            org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
        } else {
            org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
        }
    }

    /** For the comparison with the watch page: saves the finished picture of the frames in -Dshots=100,200 as files. Everything is drawn by now. */
    private static void shot() {
        if (!wanted(frames)) {
            return;
        }
        int w = Display.getWidth();
        int h = Display.getHeight();
        java.nio.ByteBuffer pixels = org.lwjgl.BufferUtils.createByteBuffer(w * h * 4);
        org.lwjgl.opengl.GL11.glReadPixels(0, 0, w, h, org.lwjgl.opengl.GL11.GL_RGBA, org.lwjgl.opengl.GL11.GL_UNSIGNED_BYTE, pixels);
        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(w, h, java.awt.image.BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int at = ((h - 1 - y) * w + x) * 4;
                image.setRGB(x, y, (pixels.get(at) & 255) << 16 | (pixels.get(at + 1) & 255) << 8 | pixels.get(at + 2) & 255);
            }
        }
        try {
            javax.imageio.ImageIO.write(image, "png", new java.io.File(System.getProperty("shotsTo", "."), frames + ".png"));
        } catch (java.io.IOException e) {
            throw new IllegalStateException(e);
        }
    }

    public static void frameDone() {
        shot();
        String[] now = lines.get(++line).split(" ");
        String hash = Long.toHexString(Peek.hash());
        if (!now[1].equals(hash)) {
            throw new IllegalStateException("Frame " + frames + ": " + hash + " and not " + now[1] + ", score " + EntityPlayer.score);
        }
        if (line + 1 == lines.size()) {
            throw new Finished();
        }
        if (++frames % 500 == 0) {
            System.out.println("same up to frame " + frames);
        }
        held = Integer.parseInt(lines.get(line + 1).split(" ")[0]);
        Peek.help(held);
        Clock.nanos += Clock.FRAME;
        paint(wanted(frames));
    }
}
