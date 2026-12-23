package com.blackoutburst.pixelstarship.Game;

import android.content.Context;
import android.media.MediaPlayer;
import com.blackoutburst.pixelstarship.R;

/**
 * Replaces the recovered MainActivity.java. Same start, pause and resume, without the ads and with a fixed screen size.
 */
public class MainActivity extends Context {
    /**
     * The size the game thinks its screen has. Sizes and most speeds follow from it, so it never changes; the page
     * scales the picture. 1920x1080 is the screen of the PC version, and the shape of the credits picture (16:9).
     */
    public static int width = 1920;
    public static int height = 1080;

    public GameCore gameView;
    private boolean launched;

    public void onCreate() {
        GameCore.menu = MediaPlayer.create(getApplicationContext(), R.raw.menu);
        GameCore.menu.setLooping(true);
        GameCore.game = MediaPlayer.create(getApplicationContext(), R.raw.game);
        GameCore.game.setLooping(true);
        gameView = new GameCore(this, null);
    }

    public void onResume() {
        if (this.launched) {
            if (!GameCore.game.isPlaying() && !GameCore.muted && !GameCore.inMenu && !GameCore.inshop) {
                GameCore.game.start();
            }
            if (!GameCore.menu.isPlaying() && !GameCore.muted && (GameCore.inMenu || GameCore.inshop)) {
                GameCore.menu.start();
            }
        }
        this.launched = true;
    }

    public void onPause() {
        if (GameCore.menu.isPlaying() && !GameCore.muted) {
            GameCore.menu.pause();
        }
        if (GameCore.game.isPlaying() && !GameCore.muted) {
            GameCore.game.pause();
        }
    }
}
