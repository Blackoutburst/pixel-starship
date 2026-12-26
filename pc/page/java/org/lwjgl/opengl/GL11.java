package org.lwjgl.opengl;

import org.newdawn.slick.opengl.Texture;
import pc.page.Canvas;

/**
 * OpenGL for the watch page: keeps the matrix, colour, texture and blend state the legacy code sets, as a graphics driver does, and hands every
 * finished rectangle to the page's JavaScript. The numbers are 32-bit floats as in a driver, so far out in a run the pictures shake as little or as
 * much as in the original.
 */
public final class GL11 {
    private static final int NEAREST = 9728;
    private static final int MAG_FILTER = 10240;

    private static float a = 1;
    private static float b;
    private static float c;
    private static float d = 1;
    private static float e;
    private static float f;
    private static float a0;
    private static float b0;
    private static float c0;
    private static float d0;
    private static float e0;
    private static float f0;

    private static float red = 1;
    private static float green = 1;
    private static float blue = 1;
    private static float alpha = 1;
    private static float u;
    private static float v;
    private static int source = 770;
    private static int destination = 771;

    private static final float[] X = new float[4];
    private static final float[] Y = new float[4];
    private static final float[] U = new float[4];
    private static final float[] V = new float[4];
    private static int corners;

    private GL11() {
    }

    /** A new picture, as DisplayManager.update() prepares it. */
    public static void newPicture() {
        glLoadIdentity();
        glBlendFunc(770, 771);
    }

    private static void glLoadIdentity() {
        a = 1;
        b = 0;
        c = 0;
        d = 1;
        e = 0;
        f = 0;
    }

    /** The legacy code never pushes twice. */
    public static void glPushMatrix() {
        a0 = a;
        b0 = b;
        c0 = c;
        d0 = d;
        e0 = e;
        f0 = f;
    }

    public static void glPopMatrix() {
        a = a0;
        b = b0;
        c = c0;
        d = d0;
        e = e0;
        f = f0;
    }

    public static void glTranslatef(float x, float y, float z) {
        e = a * x + c * y + e;
        f = b * x + d * y + f;
    }

    public static void glRotatef(float degrees, float x, float y, float z) {
        if (degrees == 0) {
            return;
        }
        double angle = degrees * (java.lang.Math.PI / 180);
        float cos = (float) java.lang.Math.cos(angle);
        float sin = (float) java.lang.Math.sin(angle);
        float a1 = a * cos + c * sin;
        float b1 = b * cos + d * sin;
        c = c * cos - a * sin;
        d = d * cos - b * sin;
        a = a1;
        b = b1;
    }

    /** Only ever given with the two "nearest" filters. A texture keeps its filter, and it is the one that was bound last that gets it. */
    public static void glTexParameteri(int target, int name, int value) {
        if (name == MAG_FILTER && Texture.bound != null) {
            Texture.bound.sharp = value == NEAREST;
        }
    }

    public static void glBlendFunc(int newSource, int newDestination) {
        source = newSource;
        destination = newDestination;
    }

    public static void glBegin(int mode) {
        corners = 0;
    }

    public static void glColor4f(float r, float g, float b, float a) {
        red = clamp(r);
        green = clamp(g);
        blue = clamp(b);
        alpha = clamp(a);
    }

    private static float clamp(float value) {
        return value < 0 ? 0 : value > 1 ? 1 : value;
    }

    public static void glTexCoord2f(float newU, float newV) {
        u = newU;
        v = newV;
    }

    public static void glVertex2f(float x, float y) {
        X[corners] = a * x + c * y + e;
        Y[corners] = b * x + d * y + f;
        U[corners] = u;
        V[corners] = v;
        corners++;
    }

    public static void glEnd() {
        if (Canvas.on && Texture.bound != null) {
            Texture t = Texture.bound;
            Canvas.quad(t.number, t.sharp, destination == 1, X[0], Y[0], X[1], Y[1], X[2], Y[2], X[3], Y[3], U[0], V[0], U[2], V[2], red, green, blue, alpha);
        }
    }
}
