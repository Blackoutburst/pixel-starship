package Entity;

import org.newdawn.slick.opengl.*;
import Graphics.*;
import org.lwjgl.input.*;
import Game.*;
import org.lwjgl.opengl.*;
import org.newdawn.slick.*;

public class ExtraPlayButton extends Entity
{
    PlaySound sound;
    private static boolean press;
    private static boolean Jpress;
    public static boolean unlocked;
    
    static {
        ExtraPlayButton.press = true;
        ExtraPlayButton.Jpress = true;
        ExtraPlayButton.unlocked = false;
    }
    
    public ExtraPlayButton(final Texture texture, final float x, final float y, final float w, final float h, final float[] color, final boolean remove, final float rotation) {
        super(texture, x, y, w, h, color, remove, rotation);
        this.sound = new PlaySound();
    }
    
    public static void init() {
        ExtraPlayButton.press = true;
    }
    
    @Override
    protected void update() {
        if (ExtraPlayButton.unlocked) {
            if (MenuKeyboard.position == 2) {
                this.color = Colors.pink;
            }
            else {
                this.color = Colors.white;
            }
        }
        else if (MenuKeyboard.position == 2) {
            this.color = Colors.gray;
        }
        else {
            this.color = Colors.white;
        }
        if (ExtraPlayButton.unlocked) {
            if (MenuKeyboard.position == 2 && Keyboard.isKeyDown(28) && !ExtraPlayButton.press) {
                EntityManager.StartExtraGame();
                if (!SoundButton.mute) {
                    this.sound.play(PlaySound.menuClic);
                }
            }
            try {
                if (MenuKeyboard.position == 2 && Controllers.getController(MenuKeyboard.index).isButtonPressed(0) && !ExtraPlayButton.Jpress) {
                    EntityManager.StartExtraGame();
                    if (!SoundButton.mute) {
                        this.sound.play(PlaySound.menuClic);
                    }
                }
            }
            catch (Exception ex) {}
        }
        if (Keyboard.isKeyDown(28)) {
            ExtraPlayButton.press = true;
        }
        else {
            ExtraPlayButton.press = false;
        }
        try {
            if (Controllers.getController(MenuKeyboard.index).isButtonPressed(0)) {
                ExtraPlayButton.Jpress = true;
            }
            else {
                ExtraPlayButton.Jpress = false;
            }
        }
        catch (Exception ex2) {}
    }
    
    @Override
    protected void render() {
        if (!EntityManager.Controles) {
            if (LangButton.lang.equals("FR")) {
                if (ExtraPlayButton.unlocked) {
                    Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 2 - Loader.text.getWidth("Extreme") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2), "Extreme", new Color(this.color[0], this.color[1], this.color[2], this.color[3]));
                }
                else {
                    Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 2 - Loader.text.getWidth("Faire au moins 10 000 points") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2), "Faire au moins 10 000 points", new Color(this.color[0], this.color[1], this.color[2], this.color[3]));
                }
            }
            else if (ExtraPlayButton.unlocked) {
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 2 - Loader.text.getWidth("Extra") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2), "Extra", new Color(this.color[0], this.color[1], this.color[2], this.color[3]));
            }
            else {
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 2 - Loader.text.getWidth("Make 10 000 points") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2), "Make 10 000 points", new Color(this.color[0], this.color[1], this.color[2], this.color[3]));
            }
        }
    }
    
    @Override
    protected void light() {
    }
}
