package Entity;

import org.newdawn.slick.opengl.*;
import java.io.*;
import org.lwjgl.input.*;
import org.lwjgl.opengl.*;
import Game.*;
import Graphics.*;

public class LangButton extends Entity
{
    PlaySound sound;
    private boolean press;
    private boolean Jpress;
    PlaySong song;
    public static String lang;
    
    static {
        LangButton.lang = "EN";
    }
    
    public LangButton(final Texture texture, final float x, final float y, final float w, final float h, final float[] color, final boolean remove, final float rotation) {
        super(texture, x, y, w, h, color, remove, rotation);
        this.sound = new PlaySound();
        this.press = true;
        this.Jpress = true;
        this.song = new PlaySong();
    }
    
    @Override
    protected void update() {
        if (MenuKeyboard.position == 7) {
            this.color = Colors.green;
        }
        else {
            this.color = Colors.white;
        }
        if (LangButton.lang.equals("FR")) {
            this.xo = 0;
        }
        else {
            this.xo = 1;
        }
        if (MenuKeyboard.position == 7 && Keyboard.isKeyDown(28) && !this.press) {
            if (LangButton.lang.equals("FR")) {
                if (!SoundButton.mute) {
                    this.sound.play(PlaySound.menuClic);
                }
                LangButton.lang = "EN";
                this.xo = 1;
            }
            else {
                if (!SoundButton.mute) {
                    this.sound.play(PlaySound.menuClic);
                }
                this.xo = 0;
                LangButton.lang = "FR";
            }
            try {
                final PrintWriter writer = new PrintWriter("HighScore", "UTF-8");
                writer.println(EntityPlayer.highScore);
                writer.println(ExtraPlayButton.unlocked);
                writer.println(EntityPlayer.extraHighScore);
                writer.println(SoundButton.mute);
                writer.println(SongButton.mute);
                writer.println(LangButton.lang);
                writer.println(LightButton.light);
                writer.close();
            }
            catch (FileNotFoundException ex) {}
            catch (UnsupportedEncodingException ex2) {}
        }
        try {
            if (MenuKeyboard.position == 7 && Controllers.getController(MenuKeyboard.index).isButtonPressed(0) && !this.Jpress) {
                if (LangButton.lang.equals("FR")) {
                    if (!SoundButton.mute) {
                        this.sound.play(PlaySound.menuClic);
                    }
                    LangButton.lang = "EN";
                    this.xo = 1;
                }
                else {
                    if (!SoundButton.mute) {
                        this.sound.play(PlaySound.menuClic);
                    }
                    this.xo = 0;
                    LangButton.lang = "FR";
                }
                try {
                    final PrintWriter writer = new PrintWriter("HighScore", "UTF-8");
                    writer.println(EntityPlayer.highScore);
                    writer.println(ExtraPlayButton.unlocked);
                    writer.println(EntityPlayer.extraHighScore);
                    writer.println(SoundButton.mute);
                    writer.println(SongButton.mute);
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
        if (!EntityManager.Controles) {
            this.texture.bind();
            GL11.glTexParameteri(3553, 10241, 9728);
            GL11.glTexParameteri(3553, 10240, 9728);
            Quads.QuadM(-Camera.scrollX + Display.getWidth() / 2 - 15.0f, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 + Loader.text.getHeight() * 4), 30.0f, 30.0f, this.color, 2.0f, this.xo, 0, 0.0f);
        }
    }
    
    @Override
    protected void light() {
    }
}
