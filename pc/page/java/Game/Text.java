package Game;

import org.lwjgl.opengl.GL11;
import org.newdawn.slick.Color;
import org.newdawn.slick.opengl.Texture;
import pc.page.Canvas;

/** Draws text as Slick's TrueTypeFont does, one rectangle per letter, from the picture FontPicture made of the game's own font. */
public final class Text {
    /** FontPicture.java writes 16 letters in a row, each in a square of this many pixels. */
    private static final int CELL = 64;
    private static final float SIZE = 16 * CELL;

    /** Texts written while the game moves on come after the picture is finished in the original too: EntityPlayer.java:180-190. */
    public static boolean later;
    private static final int MOST = 8;
    private static final float[] LATER_X = new float[MOST];
    private static final float[] LATER_Y = new float[MOST];
    private static final String[] LATER_TEXT = new String[MOST];
    private static final Color[] LATER_COLOR = new Color[MOST];
    private static int waiting;

    private final Texture letters;

    Text(Texture letters) {
        this.letters = letters;
    }

    public int getWidth(String text) {
        int width = 0;
        for (int i = 0; i < text.length(); i++) {
            width += Canvas.letterWidth(text.charAt(i));
        }
        return width;
    }

    public int getHeight() {
        return Canvas.letterHeight();
    }

    public void drawString(float x, float y, String text, Color color) {
        if (!Canvas.on) {
            return;
        }
        if (later) {
            if (waiting < MOST) {
                LATER_X[waiting] = x;
                LATER_Y[waiting] = y;
                LATER_TEXT[waiting] = text;
                LATER_COLOR[waiting++] = color;
            }
            return;
        }
        letters.bind();
        int at = 0;
        int height = getHeight();
        for (int i = 0; i < text.length(); i++) {
            char letter = text.charAt(i);
            int width = Canvas.letterWidth(letter);
            float u = (letter & 15) * CELL / SIZE;
            float v = (letter >> 4) * CELL / SIZE;
            float left = x + at;
            GL11.glBegin(7);
            GL11.glColor4f(color.r, color.g, color.b, color.a);
            GL11.glTexCoord2f(u, v);
            GL11.glVertex2f(left, y);
            GL11.glTexCoord2f(u + width / SIZE, v);
            GL11.glVertex2f(left + width, y);
            GL11.glTexCoord2f(u + width / SIZE, v + height / SIZE);
            GL11.glVertex2f(left + width, y + height);
            GL11.glTexCoord2f(u, v + height / SIZE);
            GL11.glVertex2f(left, y + height);
            GL11.glEnd();
            at += width;
        }
    }

    public void drawWaiting() {
        later = false;
        for (int i = 0; i < waiting; i++) {
            drawString(LATER_X[i], LATER_Y[i], LATER_TEXT[i], LATER_COLOR[i]);
        }
        waiting = 0;
    }
}
