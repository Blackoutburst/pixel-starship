package org.lwjgl.input;

/**
 * Stand-in. Without a controller the real library throws here, several times per frame, and the game catches it. A controller
 * nobody touches has the same effect and is much faster.
 */
public final class Controllers {
    private static final Controller IDLE = new Controller();

    private Controllers() {
    }

    public static Controller getController(int index) {
        return IDLE;
    }

    public static int getControllerCount() {
        return 0;
    }
}
