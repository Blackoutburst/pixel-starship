package Entity;

import org.newdawn.slick.opengl.*;
import Graphics.*;
import java.awt.*;
import java.net.*;
import org.lwjgl.input.*;
import Game.*;
import org.lwjgl.opengl.*;
import org.newdawn.slick.*;

public class MyButton extends Entity
{
    private boolean press;
    private boolean Jpress;
    PlaySound sound;
    
    public MyButton(final Texture texture, final float x, final float y, final float w, final float h, final float[] color, final boolean remove, final float rotation) {
        super(texture, x, y, w, h, color, remove, rotation);
        this.press = true;
        this.Jpress = true;
        this.sound = new PlaySound();
    }
    
    @Override
    protected void update() {
        if (MenuKeyboard.position == 8) {
            this.color = Colors.black;
        }
        else {
            this.color = Colors.white;
        }
        if (MenuKeyboard.position == 8 && Keyboard.isKeyDown(28) && !this.press) {
            if (!SoundButton.mute) {
                this.sound.play(PlaySound.menuClic);
            }
            if (Desktop.isDesktopSupported()) {
                try {
                    Desktop.getDesktop().browse(new URI("http://blackoutburst.freeboxos.fr/"));
                }
                catch (Exception ex) {}
            }
        }
        try {
            if (MenuKeyboard.position == 8 && Controllers.getController(MenuKeyboard.index).isButtonPressed(0) && !this.Jpress) {
                if (!SoundButton.mute) {
                    this.sound.play(PlaySound.menuClic);
                }
                if (Desktop.isDesktopSupported()) {
                    try {
                        Desktop.getDesktop().browse(new URI("http://blackoutburst.freeboxos.fr/"));
                    }
                    catch (Exception ex2) {}
                }
            }
        }
        catch (Exception ex3) {}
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
        catch (Exception ex4) {}
    }
    
    @Override
    protected void render() {
        if (!EntityManager.Controles) {
            Loader.text.drawString(0.0f, (float)(Display.getHeight() - Loader.text.getHeight()), "Blackoutburst", new Color(this.color[0], this.color[1], this.color[2], this.color[3]));
        }
    }
    
    @Override
    protected void light() {
    }
}
