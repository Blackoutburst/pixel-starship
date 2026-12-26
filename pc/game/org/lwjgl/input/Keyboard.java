package org.lwjgl.input;

/** Stand-in for LWJGL's keyboard: the held keys are set by the caller before each frame. */
public final class Keyboard {
    // One bit per action. The numbers in isKeyDown are the key codes the legacy code asks for.
    public static final int UP = 1;
    public static final int DOWN = 2;
    public static final int LEFT = 4;
    public static final int RIGHT = 8;
    public static final int SLOW = 16;
    public static final int FIRE = 32;
    public static final int RESTART = 64;

    public static int held;

    private Keyboard() {
    }

    public static boolean isKeyDown(int key) {
        switch (key) {
            case 17: // W
                return (held & UP) != 0;
            case 31: // S
                return (held & DOWN) != 0;
            case 30: // A
                return (held & LEFT) != 0;
            case 32: // D
                return (held & RIGHT) != 0;
            case 42: // left shift
                return (held & SLOW) != 0;
            case 54: // right shift
                return (held & FIRE) != 0;
            case 19: // R
                return (held & RESTART) != 0;
            default: // also Z and Q, the same actions on a French keyboard, and Escape
                return false;
        }
    }
}
