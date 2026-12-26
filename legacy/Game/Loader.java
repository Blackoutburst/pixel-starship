package Game;

import org.newdawn.slick.openal.*;
import org.newdawn.slick.*;
import org.newdawn.slick.util.*;
import org.newdawn.slick.opengl.*;
import java.io.*;
import javax.sound.sampled.*;
import java.awt.*;

public class Loader
{
    public static Audio sound;
    public static TrueTypeFont text;
    public static Clip clip;
    
    public static Texture loadPNG(final String filepath) {
        Texture texture = null;
        try {
            texture = TextureLoader.getTexture("PNG", ResourceLoader.getResourceAsStream(String.valueOf(filepath) + ".png"));
        }
        catch (Exception ex) {}
        return texture;
    }
    
    public void loadSongWAV(final String filepath) {
        try {
            Throwable t = null;
            try {
                final InputStream in = this.getClass().getResourceAsStream(String.valueOf(filepath) + ".wav");
                try {
                    final InputStream bufferedIn = new BufferedInputStream(in);
                    try {
                        final AudioInputStream audioIn = AudioSystem.getAudioInputStream(bufferedIn);
                        try {
                            final Clip clip = AudioSystem.getClip();
                            clip.open(audioIn);
                            clip.start();
                            clip.setFramePosition(0);
                            clip.start();
                            clip.loop(-1);
                        }
                        finally {
                            if (audioIn != null) {
                                audioIn.close();
                            }
                        }
                    }
                    finally {}
                }
                finally {
                    if (in != null) {
                        in.close();
                    }
                }
            }
            finally {
                if (t == null) {
                    final Throwable t2;
                    t = t2;
                }
                else {
                    final Throwable t2;
                    if (t != t2) {
                        t.addSuppressed(t2);
                    }
                }
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public static void loadFont() {
        try {
            final InputStream inputStream = ResourceLoader.getResourceAsStream("res/font.ttf");
            Font awtFont = Font.createFont(0, inputStream);
            awtFont = awtFont.deriveFont(16.0f);
            Loader.text = new TrueTypeFont(awtFont, false);
        }
        catch (Exception ex) {}
    }
}
