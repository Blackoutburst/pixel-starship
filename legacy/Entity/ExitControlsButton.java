package Entity;

import org.newdawn.slick.opengl.*;
import Graphics.*;
import org.lwjgl.input.*;
import Game.*;
import org.lwjgl.opengl.*;
import org.newdawn.slick.*;

public class ExitControlsButton extends Entity
{
    private static boolean press;
    private static boolean Jpress;
    PlaySound sound;
    
    static {
        ExitControlsButton.press = true;
        ExitControlsButton.Jpress = true;
    }
    
    public ExitControlsButton(final Texture texture, final float x, final float y, final float w, final float h, final float[] color, final boolean remove, final float rotation) {
        super(texture, x, y, w, h, color, remove, rotation);
        this.sound = new PlaySound();
    }
    
    @Override
    protected void update() {
        if (EntityManager.Controles && MenuKeyboard.position == 1) {
            this.color = Colors.red;
        }
        else {
            this.color = Colors.white;
        }
        if (MenuKeyboard.position == 1 && EntityManager.Controles && Keyboard.isKeyDown(28) && !ExitControlsButton.press) {
            EntityManager.removeControls();
            MenuKeyboard.position = 0;
            if (!SoundButton.mute) {
                this.sound.play(PlaySound.menuClic);
            }
        }
        try {
            if (MenuKeyboard.position == 1 && Controllers.getController(MenuKeyboard.index).isButtonPressed(0) && !ExitControlsButton.Jpress) {
                EntityManager.removeControls();
                MenuKeyboard.position = 0;
                if (!SoundButton.mute) {
                    this.sound.play(PlaySound.menuClic);
                }
            }
        }
        catch (Exception ex) {}
        if (Keyboard.isKeyDown(28)) {
            ExitControlsButton.press = true;
        }
        else {
            ExitControlsButton.press = false;
        }
        try {
            if (Controllers.getController(MenuKeyboard.index).isButtonPressed(0)) {
                ExitControlsButton.Jpress = true;
            }
            else {
                ExitControlsButton.Jpress = false;
            }
        }
        catch (Exception ex2) {}
    }
    
    @Override
    protected void render() {
        if (EntityManager.Controles) {
            if (LangButton.lang.equals("FR")) {
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 2 - Loader.text.getWidth("Retours") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 + Loader.text.getHeight() * 6), "Retours", new Color(this.color[0], this.color[1], this.color[2], this.color[3]));
            }
            else {
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 2 - Loader.text.getWidth("Back") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 + Loader.text.getHeight() * 6), "Back", new Color(this.color[0], this.color[1], this.color[2], this.color[3]));
            }
        }
    }
    
    @Override
    protected void light() {
    }
}
