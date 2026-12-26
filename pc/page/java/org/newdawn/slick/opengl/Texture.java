package org.newdawn.slick.opengl;

/** A picture the page has loaded. */
public class Texture {
    public static Texture bound;

    public final int number;
    /** Slick loads pictures smoothed; the legacy code switches most of them to sharp pixels. */
    public boolean sharp;

    public Texture(int number) {
        this.number = number;
    }

    public void bind() {
        bound = this;
    }
}
