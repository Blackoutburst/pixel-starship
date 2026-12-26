package Game;

import org.lwjgl.input.*;
import Entity.*;

public class MenuKeyboard
{
    private static PlaySound sound;
    public static int position;
    public static int index;
    private static boolean up;
    private static boolean down;
    private static boolean Jup;
    private static boolean Jdown;
    
    static {
        MenuKeyboard.sound = new PlaySound();
        MenuKeyboard.position = 0;
        MenuKeyboard.index = 0;
    }
    
    public static void update() {
        for (int i = 0; i < Controllers.getControllerCount(); ++i) {
            try {
                if (Controllers.getController(i).getYAxisValue() != 0.0f || Controllers.getController(i).getXAxisValue() != 0.0f) {
                    MenuKeyboard.index = i;
                }
            }
            catch (Exception ex) {}
        }
        try {
            if (Controllers.getController(MenuKeyboard.index).getYAxisValue() < -0.4f && !MenuKeyboard.Jup) {
                MenuKeyboard.Jup = true;
                --MenuKeyboard.position;
                if (!SoundButton.mute) {
                    MenuKeyboard.sound.play(PlaySound.menuMove);
                }
            }
            else if (Controllers.getController(MenuKeyboard.index).getYAxisValue() > 0.4f && !MenuKeyboard.Jdown) {
                MenuKeyboard.Jdown = true;
                ++MenuKeyboard.position;
                if (!SoundButton.mute) {
                    MenuKeyboard.sound.play(PlaySound.menuMove);
                }
            }
            if (Controllers.getController(MenuKeyboard.index).getYAxisValue() < -0.4f) {
                MenuKeyboard.Jup = true;
            }
            else {
                MenuKeyboard.Jup = false;
            }
            if (Controllers.getController(MenuKeyboard.index).getYAxisValue() > 0.4f) {
                MenuKeyboard.Jdown = true;
            }
            else {
                MenuKeyboard.Jdown = false;
            }
        }
        catch (Exception ex2) {}
        if (Keyboard.isKeyDown(200) && !MenuKeyboard.up) {
            MenuKeyboard.up = true;
            --MenuKeyboard.position;
            if (!SoundButton.mute) {
                MenuKeyboard.sound.play(PlaySound.menuMove);
            }
        }
        if (Keyboard.isKeyDown(200)) {
            MenuKeyboard.up = true;
        }
        else {
            MenuKeyboard.up = false;
        }
        if (MenuKeyboard.position < 0) {
            MenuKeyboard.position = EntityManager.Button.size() - 1;
        }
        if (Keyboard.isKeyDown(208) && !MenuKeyboard.down) {
            MenuKeyboard.down = true;
            ++MenuKeyboard.position;
            if (!SoundButton.mute) {
                MenuKeyboard.sound.play(PlaySound.menuMove);
            }
        }
        if (Keyboard.isKeyDown(208)) {
            MenuKeyboard.down = true;
        }
        else {
            MenuKeyboard.down = false;
        }
        if (MenuKeyboard.position > EntityManager.Button.size() - 1) {
            MenuKeyboard.position = 0;
        }
    }
}
