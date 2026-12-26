package Entity;

import org.newdawn.slick.opengl.*;
import Graphics.*;
import org.lwjgl.input.*;
import Game.*;
import org.lwjgl.opengl.*;
import org.newdawn.slick.*;

public class ControlsButton extends Entity
{
    PlaySound sound;
    private boolean press;
    private boolean Jpress;
    
    public ControlsButton(final Texture texture, final float x, final float y, final float w, final float h, final float[] color, final boolean remove, final float rotation) {
        super(texture, x, y, w, h, color, remove, rotation);
        this.sound = new PlaySound();
        this.press = true;
        this.Jpress = true;
    }
    
    @Override
    protected void update() {
        if (MenuKeyboard.position == 3) {
            this.color = Colors.green;
        }
        else {
            this.color = Colors.white;
        }
        if (MenuKeyboard.position == 3 && Keyboard.isKeyDown(28) && !this.press) {
            if (!SoundButton.mute) {
                this.sound.play(PlaySound.menuClic);
            }
            EntityManager.loadControls();
            MenuKeyboard.position = 0;
        }
        try {
            if (MenuKeyboard.position == 3 && Controllers.getController(MenuKeyboard.index).isButtonPressed(0) && !this.Jpress) {
                if (!SoundButton.mute) {
                    this.sound.play(PlaySound.menuClic);
                }
                EntityManager.loadControls();
                MenuKeyboard.position = 0;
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
        if (!EntityManager.Controles) {
            if (LangButton.lang.equals("FR")) {
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 2 - Loader.text.getWidth("Controles / Options") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 + Loader.text.getHeight()), "Controles / Options", new Color(this.color[0], this.color[1], this.color[2], this.color[3]));
            }
            else {
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 2 - Loader.text.getWidth("Controls / Options") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 + Loader.text.getHeight()), "Controls / Options", new Color(this.color[0], this.color[1], this.color[2], this.color[3]));
            }
        }
    }
    
    @Override
    protected void light() {
    }
}
