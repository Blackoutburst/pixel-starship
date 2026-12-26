package Entity;

import org.newdawn.slick.opengl.*;
import Graphics.*;
import org.lwjgl.input.*;
import Game.*;
import org.lwjgl.opengl.*;
import org.newdawn.slick.*;

public class IAPlayButton extends Entity
{
    PlaySound sound;
    private static boolean press;
    private static boolean Jpress;
    
    static {
        IAPlayButton.press = true;
        IAPlayButton.Jpress = true;
    }
    
    public IAPlayButton(final Texture texture, final float x, final float y, final float w, final float h, final float[] color, final boolean remove, final float rotation) {
        super(texture, x, y, w, h, color, remove, rotation);
        this.sound = new PlaySound();
    }
    
    public static void init() {
        IAPlayButton.press = true;
    }
    
    @Override
    protected void update() {
        if (MenuKeyboard.position == 1) {
            this.color = Colors.orange;
        }
        else {
            this.color = Colors.white;
        }
        if (MenuKeyboard.position == 1 && Keyboard.isKeyDown(28) && !IAPlayButton.press) {
            EntityManager.StartIAGame();
            if (!SoundButton.mute) {
                this.sound.play(PlaySound.menuClic);
            }
        }
        try {
            if (MenuKeyboard.position == 1 && Controllers.getController(MenuKeyboard.index).isButtonPressed(0) && !IAPlayButton.Jpress) {
                EntityManager.StartIAGame();
                if (!SoundButton.mute) {
                    this.sound.play(PlaySound.menuClic);
                }
            }
        }
        catch (Exception ex) {}
        if (Keyboard.isKeyDown(28)) {
            IAPlayButton.press = true;
        }
        else {
            IAPlayButton.press = false;
        }
        try {
            if (Controllers.getController(MenuKeyboard.index).isButtonPressed(0)) {
                IAPlayButton.Jpress = true;
            }
            else {
                IAPlayButton.Jpress = false;
            }
        }
        catch (Exception ex2) {}
    }
    
    @Override
    protected void render() {
        if (!EntityManager.Controles) {
            if (LangButton.lang.equals("FR")) {
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 2 - Loader.text.getWidth("Jouer avec une IA") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 - Loader.text.getHeight()), "Jouer avec une IA", new Color(this.color[0], this.color[1], this.color[2], this.color[3]));
            }
            else {
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 2 - Loader.text.getWidth("Play with AI") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 - Loader.text.getHeight()), "Play with AI", new Color(this.color[0], this.color[1], this.color[2], this.color[3]));
            }
        }
    }
    
    @Override
    protected void light() {
    }
}
