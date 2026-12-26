package org.lwjgl.input;

/** Stand-in: a controller nobody touches. */
public final class Controller {
    public float getXAxisValue() {
        return 0;
    }

    public float getYAxisValue() {
        return 0;
    }

    public boolean isButtonPressed(int button) {
        return false;
    }
}
