package web;

import android.content.res.Resources;
import android.view.MotionEvent;
import com.blackoutburst.pixelstarship.Buttons.ButtonManager;
import com.blackoutburst.pixelstarship.Buttons.QualityButton;
import com.blackoutburst.pixelstarship.Entity.EntityManager;
import com.blackoutburst.pixelstarship.Entity.EntityPlayer;
import com.blackoutburst.pixelstarship.Entity.KeyboardShip;
import com.blackoutburst.pixelstarship.Game.GameCore;
import com.blackoutburst.pixelstarship.Game.MainActivity;

/** Starts Blackout's game in the page and passes the page's events on to it. */
public final class Main implements Game {
    /** Neither down, up nor move: the game does nothing with it. */
    private static final float NO_TOUCH = MotionEvent.ACTION_CANCEL;

    private final MainActivity activity = new MainActivity();
    private final KeyboardShip keyboardShip = new KeyboardShip();

    public static void main(String[] args) {
        Main main = new Main();
        main.activity.onCreate();
        Platform.get().run(main, String.join(" ", Resources.requestedNames()));
    }

    @Override
    public void start() {
        activity.onResume();
        activity.gameView.createSurface(MainActivity.width, MainActivity.height);
    }

    @Override
    public void tick(int right, int down, boolean slow, boolean draw) {
        Gl.INSTANCE.drawing = draw;
        // Touches first, as on Android: they are queued and run at the start of the frame.
        activity.gameView.runQueue();
        keyboardShip.beforeFrame(right, down, slow);
        activity.gameView.drawFrame();
        keyboardShip.afterFrame();
        Gl.INSTANCE.flush();
    }

    @Override
    public void touch(int action, float x, float y) {
        activity.gameView.onTouchEvent(new MotionEvent(action, x, y));
    }

    /** Escape does what the pause and continue buttons do. */
    @Override
    public void escape() {
        if (GameCore.inMenu || EntityPlayer.rDeath) {
            return;
        }
        releaseTouch();
        if (GameCore.pause) {
            ButtonManager.game();
        } else {
            ButtonManager.pause();
        }
    }

    /** R does what the restart button does, while that button is on the screen. */
    @Override
    public void restart() {
        if (GameCore.inMenu || !GameCore.dead) {
            return;
        }
        releaseTouch();
        ButtonManager.game();
        EntityPlayer.gamecrystal = 0;
        EntityPlayer.gamecoin = 0;
        EntityManager.initGame();
    }

    @Override
    public void releaseTouch() {
        GameCore.eventType = NO_TOUCH;
    }

    @Override
    public void pageHidden() {
        activity.onPause();
    }

    @Override
    public void pageShown() {
        activity.onResume();
    }

    @Override
    public String state() {
        return "{\"inMenu\":" + GameCore.inMenu
                + ",\"inShop\":" + GameCore.inshop
                + ",\"option\":" + GameCore.option
                + ",\"credit\":" + GameCore.credit
                + ",\"pause\":" + GameCore.pause
                + ",\"dying\":" + EntityPlayer.rDeath
                + ",\"dead\":" + GameCore.dead
                + ",\"score\":" + GameCore.score
                + ",\"highscore\":" + GameCore.highscore
                + ",\"coins\":" + EntityPlayer.coin
                + ",\"crystals\":" + EntityPlayer.power_crystal
                + ",\"runCoins\":" + EntityPlayer.gamecoin
                + ",\"runCrystals\":" + EntityPlayer.gamecrystal
                + ",\"camera\":" + GameCore.xCamera
                + ",\"speed\":" + GameCore.speed
                + ",\"quality\":" + QualityButton.quality
                + ",\"muted\":" + GameCore.muted
                + ",\"menuMusic\":" + GameCore.menu.isPlaying()
                + ",\"gameMusic\":" + GameCore.game.isPlaying()
                + ",\"ship\":" + keyboardShip.state()
                + "}";
    }
}
