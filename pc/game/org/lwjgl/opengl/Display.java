package org.lwjgl.opengl;

/** Stand-in for LWJGL's window: only its size, which the rules read everywhere. */
public final class Display {
    /** Blackout's screen. The game is full screen, at the size of the desktop (DisplayManager.java:37). */
    public static final int WIDTH = 1920;
    public static final int HEIGHT = 1080;

    private Display() {
    }

    public static int getWidth() {
        return WIDTH;
    }

    public static int getHeight() {
        return HEIGHT;
    }

    public static void destroy() {
    }
}
