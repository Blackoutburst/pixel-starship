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
        return new Bitmap(name, Platform.get().imageWidth(name), Platform.get().imageHeight(name));
    }
}
