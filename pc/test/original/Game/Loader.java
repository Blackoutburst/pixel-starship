package Game;

import java.awt.Font;
import java.io.FileInputStream;
import java.io.InputStream;
import org.newdawn.slick.TrueTypeFont;
import org.newdawn.slick.opengl.Texture;

import org.newdawn.slick.util.ResourceLoader;

/** legacy/Game/Loader.java without loadSongWAV, which nothing calls and the decompiler left broken. Its text tells when a frame is finished. */
public class Loader {
    public static TrueTypeFont text;

    public static Texture loadPNG(String path) {
        try {
            return org.newdawn.slick.opengl.TextureLoader.getTexture("PNG", ResourceLoader.getResourceAsStream(path + ".png"));
        } catch (Exception e) {
            throw new IllegalStateException(path, e);
        }
    }

    public static void loadFont() {
        try {
            InputStream in = ResourceLoader.getResourceAsStream("res/font.ttf");
            text = new TrueTypeFont(Font.createFont(Font.TRUETYPE_FONT, in).deriveFont(16.0f), false) {
                @Override
                public void drawString(float x, float y, String what, org.newdawn.slick.Color color) {
                    super.drawString(x, y, what, color);
                    if (what.startsWith("Power : ")) {
                        ref.Original.frameDone();
                    }
                }
            };
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
