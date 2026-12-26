package web;

import com.blackoutburst.pixelstarship.Game.Texture;
import com.blackoutburst.pixelstarship.Graphics.Colors;
import com.blackoutburst.pixelstarship.Graphics.Render;
import javax.microedition.khronos.opengles.GL10;

/**
 * Speed for the bot page: in a frame that nobody will see, the original's Render is not called at all. It changes nothing
 * in the game, it only draws. {@link web.build.BotCalls} sends the game's calls here.
 */
public final class BotRender {
    private BotRender() {
    }

    public static void quadS(GL10 gl, Texture texture, float x, float y, float width, float height, Colors color, int rotation) {
        if (Gl.INSTANCE.drawing) {
            Render.quadS(gl, texture, x, y, width, height, color, rotation);
        }
    }

    public static void quadS(GL10 gl, Texture texture, float x, float y, float width, float height, Colors color, float rotation) {
        if (Gl.INSTANCE.drawing) {
            Render.quadS(gl, texture, x, y, width, height, color, rotation);
        }
    }
}
