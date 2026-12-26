package Entity;

import org.newdawn.slick.opengl.*;
import Graphics.*;
import org.lwjgl.input.*;
import Game.*;
import org.lwjgl.opengl.*;
import org.newdawn.slick.*;

public class PlayButton extends Entity
{
    private static boolean press;
    private static boolean Jpress;
    PlaySound sound;
    
    static {
        PlayButton.press = true;
        PlayButton.Jpress = true;
    }
    
    public PlayButton(final Texture texture, final float x, final float y, final float w, final float h, final float[] color, final boolean remove, final float rotation) {
        super(texture, x, y, w, h, color, remove, rotation);
        this.sound = new PlaySound();
    }
    
    public static void init() {
        PlayButton.press = true;
    }
    
    @Override
    protected void update() {
        if (MenuKeyboard.position == 0) {
            this.color = Colors.Dblue;
        }
        else {
            this.color = Colors.white;
        }
        if (MenuKeyboard.position == 0 && Keyboard.isKeyDown(28) && !PlayButton.press) {
            EntityManager.StartGame();
            if (!SoundButton.mute) {
                this.sound.play(PlaySound.menuClic);
            }
        }
        try {
            if (MenuKeyboard.position == 0 && Controllers.getController(MenuKeyboard.index).isButtonPressed(0) && !PlayButton.Jpress) {
                EntityManager.StartGame();
                if (!SoundButton.mute) {
                    this.sound.play(PlaySound.menuClic);
                }
            }
        }
        catch (Exception ex) {}
        if (Keyboard.isKeyDown(28)) {
            PlayButton.press = true;
        }
        else {
            PlayButton.press = false;
        }
        try {
            if (Controllers.getController(MenuKeyboard.index).isButtonPressed(0)) {
                PlayButton.Jpress = true;
            }
            else {
                PlayButton.Jpress = false;
            }
        }
        catch (Exception ex2) {}
    }
    
    @Override
    protected void render() {
        if (!EntityManager.Controles) {
            if (LangButton.lang.equals("FR")) {
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 2 - Loader.text.getWidth("Jouer") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 - Loader.text.getHeight() * 2), "Jouer", new Color(this.color[0], this.color[1], this.color[2], this.color[3]));
            }
            else {
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 2 - Loader.text.getWidth("Play") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 - Loader.text.getHeight() * 2), "Play", new Color(this.color[0], this.color[1], this.color[2], this.color[3]));
            }
        }
    }
    
    @Override
    protected void light() {
    }
}
