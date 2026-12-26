package org.newdawn.slick;

/** Slick's colours, as far as the legacy code uses them. */
public class Color {
    public static final Color white = new Color(1, 1, 1, 1);
    public static final Color cyan = new Color(0, 1, 1, 1);
    public static final Color green = new Color(0, 1, 0, 1);
    public static final Color gray = new Color(0.5f, 0.5f, 0.5f, 1);

    public final float r;
    public final float g;
    public final float b;
    public final float a;

    public Color(float r, float g, float b, float a) {
        this.r = r;
        this.g = g;
        this.b = b;
        this.a = a;
    }
}
