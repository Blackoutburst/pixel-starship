package android.graphics;

import android.content.res.Resources;
import web.Platform;

/** Android stand-in. */
public class BitmapFactory {
    public static class Options {
        public boolean inScaled;
    }

    public static Bitmap decodeResource(Resources resources, int id, Options options) {
        String name = Resources.nameOf(id);
        Platform page = Platform.get();
        return new Bitmap(name, (int) page.picture(name, Platform.WIDTH), (int) page.picture(name, Platform.HEIGHT));
    }
}
