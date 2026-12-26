package Entity;

import org.newdawn.slick.opengl.*;
import Graphics.*;
import org.lwjgl.input.*;
import Game.*;
import org.lwjgl.opengl.*;
import org.newdawn.slick.*;

public class PauseExitButton extends Entity
{
    private boolean press;
    private boolean Jpress;
    PlaySound sound;
    
    public PauseExitButton(final Texture texture, final float x, final float y, final float w, final float h, final float[] color, final boolean remove, final float rotation) {
        super(texture, x, y, w, h, color, remove, rotation);
        this.press = true;
        this.Jpress = true;
        this.sound = new PlaySound();
    }
    
    @Override
    protected void update() {
        if (MenuKeyboard.position == 1) {
            this.color = Colors.red;
        }
        else {
            this.color = Colors.white;
        }
        if (MenuKeyboard.position == 1 && Keyboard.isKeyDown(28) && !this.press) {
            MenuKeyboard.position = 0;
            EntityManager.init();
            if (!SoundButton.mute) {
                this.sound.play(PlaySound.menuClic);
            }
        }
        try {
            if (MenuKeyboard.position == 1 && Controllers.getController(MenuKeyboard.index).isButtonPressed(0) && !this.Jpress) {
                MenuKeyboard.position = 0;
                EntityManager.init();
                if (!SoundButton.mute) {
                    this.sound.play(PlaySound.menuClic);
                }
            }
        }
        catch (Exception ex) {}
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
        catch (Exception ex2) {}
    }
    
    @Override
    protected void render() {
        if (LangButton.lang.equals("FR")) {
            Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 2 - Loader.text.getWidth("Quitter") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 + Loader.text.getHeight() * 2), "Quitter", new Color(this.color[0], this.color[1], this.color[2], this.color[3]));
        }
        else {
            Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 2 - Loader.text.getWidth("Exit") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 + Loader.text.getHeight() * 2), "Exit", new Color(this.color[0], this.color[1], this.color[2], this.color[3]));
        }
    }
    
    @Override
    protected void light() {
    }
}
