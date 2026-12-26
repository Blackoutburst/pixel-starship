package Entity;

import org.newdawn.slick.opengl.*;
import java.io.*;
import org.lwjgl.input.*;
import org.lwjgl.opengl.*;
import Game.*;
import Graphics.*;

public class SongButton extends Entity
{
    PlaySound sound;
    private boolean press;
    private boolean Jpress;
    PlaySong song;
    public static boolean mute;
    
    static {
        SongButton.mute = false;
    }
    
    public SongButton(final Texture texture, final float x, final float y, final float w, final float h, final float[] color, final boolean remove, final float rotation) {
        super(texture, x, y, w, h, color, remove, rotation);
        this.sound = new PlaySound();
        this.press = true;
        this.Jpress = true;
        this.song = new PlaySong();
    }
    
    @Override
    protected void update() {
        if (MenuKeyboard.position == 6) {
            this.color = Colors.gold;
        }
        else if (SongButton.mute) {
            this.xo = 1;
            this.color = Colors.red;
        }
        else {
            this.xo = 0;
            this.color = Colors.green;
        }
        if (MenuKeyboard.position == 6 && Keyboard.isKeyDown(28) && !this.press) {
            if (!SongButton.mute) {
                if (!SoundButton.mute) {
                    this.sound.play(PlaySound.menuClic);
                }
                PlaySong.menu.stop();
                SongButton.mute = true;
                this.xo = 1;
                this.color = Colors.red;
            }
            else {
                if (!SoundButton.mute) {
                    this.sound.play(PlaySound.menuClic);
                }
                this.song.menu();
                this.xo = 0;
                SongButton.mute = false;
                this.color = Colors.green;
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
            if (MenuKeyboard.position == 6 && Controllers.getController(MenuKeyboard.index).isButtonPressed(0) && !this.Jpress) {
                if (!SongButton.mute) {
                    if (!SoundButton.mute) {
                        this.sound.play(PlaySound.menuClic);
                    }
                    SongButton.mute = true;
                    PlaySong.menu.stop();
                    this.xo = 1;
                    this.color = Colors.red;
                }
                else {
                    if (!SoundButton.mute) {
                        this.sound.play(PlaySound.menuClic);
                    }
                    this.song.menu();
                    this.xo = 0;
                    SongButton.mute = false;
                    this.color = Colors.green;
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
            Quads.QuadM(-Camera.scrollX + Display.getWidth() / 2 + 15.0f, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 + Loader.text.getHeight() * 3), 30.0f, 30.0f, this.color, 2.0f, this.xo, 1, 0.0f);
        }
    }
    
    @Override
    protected void light() {
    }
}
