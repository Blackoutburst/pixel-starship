package Game;

import Display.*;
import Entity.*;
import Graphics.*;
import org.lwjgl.input.*;
import org.lwjgl.*;

public class Init
{
    private static PlaySong song;
    private static PlaySound sound;
    
    static {
        Init.song = new PlaySong();
        Init.sound = new PlaySound();
    }
    
    public static void init() {
        DisplayManager.create();
        TextureLoader.load();
        Loader.loadFont();
        HighScore.init();
        Init.song.load();
        if (!SongButton.mute) {
            Init.song.menu();
        }
        Init.sound.load();
        EntityManager.init();
        LightManager.init();
        try {
            Controllers.create();
        }
        catch (LWJGLException e) {
            e.printStackTrace();
        }
        Update.update();
    }
}
