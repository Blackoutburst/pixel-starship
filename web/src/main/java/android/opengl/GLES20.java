package android.opengl;

import web.Gl;

/** Android stand-in: the OpenGL ES 2 calls the game mixes in. */
public class GLES20 {
    public static void glTexParameteri(int target, int name, int value) {
        Gl.INSTANCE.glTexParameterf(target, name, value);
    }

    /** Never reached: no texture in the game asks for mipmaps. */
    public static void glGenerateMipmap(int target) {
    }
}
