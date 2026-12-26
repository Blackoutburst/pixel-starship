package Game;

import javax.sound.sampled.*;

public class PlaySong
{
    public static Clip menu;
    public static Clip game;
    public static Clip extra;
    public static AudioInputStream inputStreamMenu;
    public static AudioInputStream inputStreamGame;
    public static AudioInputStream inputStreamExtra;
    
    public void load() {
        try {
            PlaySong.inputStreamMenu = AudioSystem.getAudioInputStream(this.getClass().getResource("/song/menu.wav"));
            (PlaySong.menu = AudioSystem.getClip()).open(PlaySong.inputStreamMenu);
            PlaySong.inputStreamGame = AudioSystem.getAudioInputStream(this.getClass().getResource("/song/game.wav"));
            (PlaySong.game = AudioSystem.getClip()).open(PlaySong.inputStreamGame);
            PlaySong.inputStreamExtra = AudioSystem.getAudioInputStream(this.getClass().getResource("/song/extra.wav"));
            (PlaySong.extra = AudioSystem.getClip()).open(PlaySong.inputStreamExtra);
        }
        catch (Exception ex) {}
    }
    
    public void menu() {
        try {
            PlaySong.menu.setFramePosition(0);
            PlaySong.menu.loop(-1);
            PlaySong.menu.start();
        }
        catch (Exception ex) {}
    }
    
    public void game() {
        try {
            PlaySong.game.setFramePosition(0);
            PlaySong.game.loop(-1);
            PlaySong.game.start();
        }
        catch (Exception ex) {}
    }
    
    public void extra() {
        try {
            PlaySong.extra.setFramePosition(0);
            PlaySong.extra.loop(-1);
            PlaySong.extra.start();
        }
        catch (Exception ex) {}
    }
}
