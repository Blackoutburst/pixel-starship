package web;

import android.content.res.Resources;
import android.view.MotionEvent;
import com.blackoutburst.pixelstarship.Buttons.ButtonManager;
import com.blackoutburst.pixelstarship.Entity.BotEyes;
import com.blackoutburst.pixelstarship.Entity.EntityManager;
import com.blackoutburst.pixelstarship.Entity.KeyboardShip;
import com.blackoutburst.pixelstarship.Game.GameCore;
import com.blackoutburst.pixelstarship.Game.MainActivity;
import com.blackoutburst.pixelstarship.Particles.BurntOut;
import com.blackoutburst.pixelstarship.Particles.ParticlesManager;
import com.blackoutburst.pixelstarship.Projectiles.Projectiles;
import com.blackoutburst.pixelstarship.Projectiles.ProjectilesManager;
import org.teavm.jso.JSBody;
import web.bot.BotGame;
import web.bot.Eyes;
import web.bot.StaticRandom;

/**
 * Blackout's game for the page where a bot plays. A program of its own (bot/js/game.js), so that the normal game's stays
 * as it is. The bot steers with the same {@link KeyboardShip} as the keys of the normal page.
 */
public final class BotMain implements BotGame {
    /** Buttons ignore the first frames after they appear. */
    private static final int MENU_FRAMES = 10;
    private static final float PLAY_X = 960;
    private static final float PLAY_Y = 220;

    private final MainActivity activity = new MainActivity();
    private KeyboardShip keyboardShip = new KeyboardShip();
    private double shipCamera;

    @JSBody(params = {"game", "pictures"}, script = "window.pixelStarshipPlatform.run(game, pictures);")
    private static native void run(BotGame game, String pictures);

    public static void main(String[] args) {
        BotMain main = new BotMain();
        main.activity.onCreate();
        run(main, String.join(" ", Resources.requestedNames()));
    }

    @Override
    public void start() {
        activity.onResume();
        activity.gameView.createSurface(MainActivity.width, MainActivity.height);
    }

    /** The same steps in the same order as in training, so that the same random numbers give the same run. */
    @Override
    public void reset() {
        GameCore.readConfig();
        GameCore.readStat();
        GameCore.readScore();
        GameCore.pause = false;
        GameCore.score = 0;
        GameCore.eventType = -1;
        GameCore.xTouch = 0;
        GameCore.yTouch = 0;
        // The original keeps shots from the last run on a restart. In a freshly opened page there are none.
        ProjectilesManager.player.clear();
        ProjectilesManager.ennemie.clear();
        ParticlesManager.particles.clear();
        BotEyes.forgetRun();

        StaticRandom.OfEntities.renew();
        EntityManager.menu();
        StaticRandom.OfParticles.renew();
        ParticlesManager.init();
        ButtonManager.mainMenu();
        keyboardShip = new KeyboardShip();
        for (int i = 0; i < MENU_FRAMES; i++) {
            tick(0, 0, false, false);
        }
        activity.gameView.onTouchEvent(new MotionEvent(MotionEvent.ACTION_DOWN, PLAY_X, PLAY_Y));
        tick(0, 0, false, false);
        activity.gameView.onTouchEvent(new MotionEvent(MotionEvent.ACTION_UP, PLAY_X, PLAY_Y));
        tick(0, 0, false, false);
        if (GameCore.inMenu || GameCore.score != 1) {
            throw new IllegalStateException("The run did not start");
        }
    }

    @Override
    public void tick(int right, int down, boolean slow, boolean draw) {
        Gl.INSTANCE.drawing = draw;
        BurntOut.remove();
        activity.gameView.runQueue();
        keyboardShip.beforeFrame(right, down, slow);
        shipCamera = GameCore.xCamera;
        activity.gameView.drawFrame();
        keyboardShip.afterFrame();
        Gl.INSTANCE.flush();
    }

    @Override
    public void look(Eyes eyes) {
        BotEyes.look(eyes, shipCamera);
        float shot = GameCore.screenW / 150 + 2; // LazerEnnemie.update
        for (Projectiles p : ProjectilesManager.ennemie) {
            if (!p.isRemove()) {
                eyes.hazard(p.getX() - (double) GameCore.xCamera, p.getY(), p.getWidth(), p.getHeight(),
                        p.getDirection().x * (double) shot - GameCore.speed, p.getDirection().y * (double) shot, true);
            }
        }
    }

    @Override
    public int score() {
        return GameCore.score;
    }

    @Override
    public int shield() {
        return BotEyes.shield();
    }

    @Override
    public boolean dying() {
        return BotEyes.dying();
    }
}
