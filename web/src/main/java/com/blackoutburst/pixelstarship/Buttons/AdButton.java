package com.blackoutburst.pixelstarship.Buttons;

import android.view.MotionEvent;
import com.blackoutburst.pixelstarship.Game.GameCore;
import com.blackoutburst.pixelstarship.Game.Texture;
import com.blackoutburst.pixelstarship.Graphics.Colors;
import com.blackoutburst.pixelstarship.Graphics.Render;
import com.blackoutburst.pixelstarship.Graphics.TextureLoader;
import javax.microedition.khronos.opengles.GL10;

/**
 * Replaces the recovered AdButton.java. There is no ad and nothing to click: the death screen opens the way the
 * original looked after its ad button had been used, with Restart and Exit moved to the middle.
 *
 * The class stays because the original also draws the "Game Over" title here.
 */
public class AdButton extends Button {
    public static boolean enabled = true;

    public AdButton(Texture texture, Texture texture2, float f, float f2, float f3, float f4, Colors colors, int i, boolean z, int i2) {
        super(texture, texture2, f, f2, f3, f4, colors, i, z, i2);
        enabled = false;
        Button restart = ButtonManager.buttons.get(0);
        restart.setX(restart.getX() - ((GameCore.screenW / 3) / 2));
        Button exit = ButtonManager.buttons.get(1);
        exit.setX(exit.getX() - ((GameCore.screenW / 3) / 2));
    }

    @Override
    public void update(MotionEvent motionEvent) {
    }

    @Override
    protected void render(GL10 gl10) {
        Render.quadS(gl10, TextureLoader.game_over, GameCore.xCamera + this.x + ((GameCore.screenW / 3) / 2), ((GameCore.screenH / 2) - (((GameCore.screenW / 3) / 4) / 2)) - ((GameCore.screenW / 3) / 2), this.width, this.height / 4.0f, Colors.WHITE, 0);
    }
}
