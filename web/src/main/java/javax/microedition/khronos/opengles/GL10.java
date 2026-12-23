package javax.microedition.khronos.opengles;

import java.nio.Buffer;

/** Android stand-in: the part of OpenGL ES 1 that Pixel Starship calls. */
public interface GL10 {
    void glEnable(int capability);

    void glDisable(int capability);

    void glEnableClientState(int array);

    void glBlendFunc(int source, int destination);

    void glClearColor(float red, float green, float blue, float alpha);

    void glClear(int mask);

    void glViewport(int x, int y, int width, int height);

    void glMatrixMode(int mode);

    void glLoadIdentity();

    void glOrthof(float left, float right, float bottom, float top, float near, float far);

    void glPushMatrix();

    void glPopMatrix();

    void glTranslatef(float x, float y, float z);

    void glRotatef(float degrees, float x, float y, float z);

    void glScalef(float x, float y, float z);

    void glColor4f(float red, float green, float blue, float alpha);

    void glBindTexture(int target, int id);

    void glTexParameterf(int target, int name, float value);

    void glVertexPointer(int size, int type, int stride, Buffer pointer);

    void glTexCoordPointer(int size, int type, int stride, Buffer pointer);

    void glDrawArrays(int mode, int first, int count);
}
