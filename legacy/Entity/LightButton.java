package Entity;

import org.newdawn.slick.opengl.*;
import Graphics.*;
import java.io.*;
import org.lwjgl.input.*;
import Game.*;
import org.lwjgl.opengl.*;
import org.newdawn.slick.*;

public class LightButton extends Entity
{
    PlaySound sound;
    private boolean press;
    private boolean Jpress;
    public static int light;
    PlaySong song;
    public static boolean mute;
    
    static {
        LightButton.light = 1;
        LightButton.mute = false;
    }
    
    public LightButton(final Texture texture, final float x, final float y, final float w, final float h, final float[] color, final boolean remove, final float rotation) {
        super(texture, x, y, w, h, color, remove, rotation);
        this.sound = new PlaySound();
        this.press = true;
        this.Jpress = true;
        this.song = new PlaySong();
    }
    
    @Override
    protected void update() {
        if (EntityManager.Controles && MenuKeyboard.position == 0) {
            this.color = Colors.blue;
        }
        else {
            this.color = Colors.white;
        }
        if (MenuKeyboard.position == 0 && EntityManager.Controles && Keyboard.isKeyDown(28) && !this.press) {
            if (!SoundButton.mute) {
                this.sound.play(PlaySound.menuClic);
            }
            if (LightButton.light == 0) {
                LightButton.light = 1;
            }
            else if (LightButton.light == 1) {
                LightButton.light = 2;
            }
            else if (LightButton.light == 2) {
                LightButton.light = 3;
            }
            else if (LightButton.light == 3) {
                LightButton.light = 0;
            }
            try {
                final PrintWriter writer = new PrintWriter("HighScore", "UTF-8");
                writer.println(EntityPlayer.highScore);
                writer.println(ExtraPlayButton.unlocked);
                writer.println(EntityPlayer.extraHighScore);
                writer.println(SoundButton.mute);
                writer.println(LightButton.mute);
                writer.println(LangButton.lang);
                writer.println(LightButton.light);
                writer.close();
            }
            catch (FileNotFoundException ex) {}
            catch (UnsupportedEncodingException ex2) {}
        }
        try {
            if (MenuKeyboard.position == 0 && Controllers.getController(MenuKeyboard.index).isButtonPressed(0) && !this.Jpress) {
                if (!SoundButton.mute) {
                    this.sound.play(PlaySound.menuClic);
                }
                if (LightButton.light == 0) {
                    LightButton.light = 1;
                }
                else if (LightButton.light == 1) {
                    LightButton.light = 2;
                }
                else if (LightButton.light == 2) {
                    LightButton.light = 3;
                }
                else if (LightButton.light == 3) {
                    LightButton.light = 0;
                }
                try {
                    final PrintWriter writer = new PrintWriter("HighScore", "UTF-8");
                    writer.println(EntityPlayer.highScore);
                    writer.println(ExtraPlayButton.unlocked);
                    writer.println(EntityPlayer.extraHighScore);
                    writer.println(SoundButton.mute);
                    writer.println(LightButton.mute);
                    writer.println(LangButton.lang);
                    writer.println(LightButton.light);
                    writer.close();
                }
                catch (FileNotFoundException | UnsupportedEncodingException ex3) {}
            }
        }
        catch (Exception ex4) {}
        if (Keyboard.isKeyDown(28)) {
            this.press = true;
        }
        else {
            this.press = false;
        }
        try {
            if (Controllers.getController(MenuKeyboard.index).isButtonPressed(0)) {
                this.Jpress = true;
            }
            else {
                this.Jpress = false;
            }
        }
        catch (Exception ex5) {}
    }
    
    @Override
    protected void render() {
        if (EntityManager.Controles) {
            if (LangButton.lang.equals("FR")) {
                if (LightButton.light == 0) {
                    Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 2 - Loader.text.getWidth("Lumi\u00e8re : non") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 + Loader.text.getHeight() * 5), "Lumi\u00e8re : non", new Color(this.color[0], this.color[1], this.color[2], this.color[3]));
                }
                else if (LightButton.light == 1) {
                    Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 2 - Loader.text.getWidth("Lumi\u00e8re : basse") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 + Loader.text.getHeight() * 5), "Lumi\u00e8re : basse", new Color(this.color[0], this.color[1], this.color[2], this.color[3]));
                }
                else if (LightButton.light == 2) {
                    Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 2 - Loader.text.getWidth("Lumi\u00e8re : moyen") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 + Loader.text.getHeight() * 5), "Lumi\u00e8re : moyen", new Color(this.color[0], this.color[1], this.color[2], this.color[3]));
                }
                else if (LightButton.light == 3) {
                    Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 2 - Loader.text.getWidth("Lumi\u00e8re : maximum") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 + Loader.text.getHeight() * 5), "Lumi\u00e8re : maximum", new Color(this.color[0], this.color[1], this.color[2], this.color[3]));
                }
            }
            else if (LightButton.light == 0) {
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 2 - Loader.text.getWidth("Light : off") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 + Loader.text.getHeight() * 5), "Light : off", new Color(this.color[0], this.color[1], this.color[2], this.color[3]));
            }
            else if (LightButton.light == 1) {
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 2 - Loader.text.getWidth("Light : low") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 + Loader.text.getHeight() * 5), "Light : low", new Color(this.color[0], this.color[1], this.color[2], this.color[3]));
            }
            else if (LightButton.light == 2) {
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 2 - Loader.text.getWidth("Light : medium") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 + Loader.text.getHeight() * 5), "Light : medium", new Color(this.color[0], this.color[1], this.color[2], this.color[3]));
            }
            else if (LightButton.light == 3) {
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 2 - Loader.text.getWidth("Light : ultra") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 + Loader.text.getHeight() * 5), "Light : ultra", new Color(this.color[0], this.color[1], this.color[2], this.color[3]));
            }
        }
    }
    
    @Override
    protected void light() {
    }
}
