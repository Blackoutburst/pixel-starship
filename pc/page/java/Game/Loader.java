package Game;

import org.newdawn.slick.opengl.Texture;
import pc.page.Canvas;

/** Takes the place of legacy/Game/Loader.java: the page loads the pictures and the letters. */
public final class Loader {
    private static int textures;
    public static final Text text = new Text(loadPNG("font"));

    private Loader() {
    }

    public static Texture loadPNG(String path) {
        Canvas.picture(textures, path);
        return new Texture(textures++);
    }
}
