package android.opengl;

import web.Gl;

/** Android stand-in: the static OpenGL calls of the game's Texture class. */
public class GLES10 {
    public static void glGenTextures(int count, int[] ids, int offset) {
        for (int i = 0; i < count; i++) {
            ids[offset + i] = Gl.INSTANCE.createTexture();
        }
    }

    public static void glDeleteTextures(int count, int[] ids, int offset) {
    }

    public static void glBindTexture(int target, int id) {
        Gl.INSTANCE.glBindTexture(target, id);
    }

    public static void glTexParameterf(int target, int name, float value) {
        Gl.INSTANCE.glTexParameterf(target, name, value);
    }
}
