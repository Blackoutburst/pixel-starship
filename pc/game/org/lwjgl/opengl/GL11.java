package org.lwjgl.opengl;

/** Stand-in for OpenGL: draws nothing. */
public final class GL11 {
    private GL11() {
    }

    public static void glTexParameteri(int target, int name, int value) {
    }

    public static void glBlendFunc(int source, int destination) {
    }

    public static void glTranslatef(float x, float y, float z) {
    }
}
