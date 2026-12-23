package android.opengl;

import android.graphics.Bitmap;
import web.Gl;

/** Android stand-in. */
public class GLUtils {
    public static void texImage2D(int target, int level, Bitmap bitmap, int border) {
        Gl.INSTANCE.uploadTexture(bitmap.name);
    }
}
