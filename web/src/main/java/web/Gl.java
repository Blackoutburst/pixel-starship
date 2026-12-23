package web;

import java.nio.Buffer;
import javax.microedition.khronos.opengles.GL10;

/**
 * OpenGL ES 1 for the game, on WebGL. Everything in the game is a textured rectangle, so this keeps the matrix, colour,
 * texture and blend state the game sets, turns each rectangle into four screen corners and hands them over in batches.
 */
public final class Gl implements GL10 {
    public static final Gl INSTANCE = new Gl();

    private static final int GL_PROJECTION = 5889;
    private static final int GL_TEXTURE_MIN_FILTER = 10241;
    private static final int GL_NEAREST = 9728;
    private static final int GL_TRIANGLE_STRIP = 5;

    private static final int FLOATS_PER_QUAD = 4 * 8;
    private static final int BATCH_QUADS = 256;

    /** False while the game catches up: it still counts the frame, but nobody will see it. */
    boolean drawing = true;

    private Matrix projection = new Matrix();
    private Matrix modelView = new Matrix();
    private boolean projectionMode;
    private final Matrix[] stack = new Matrix[32];
    private int stackSize;

    private float red = 1;
    private float green = 1;
    private float blue = 1;
    private float alpha = 1;
    private float clearRed;
    private float clearGreen;
    private float clearBlue;
    private int blendSource = 1;
    private int blendDestination;
    private int texture;
    private final boolean[] smooth = new boolean[1024];

    private final float[] batch = new float[BATCH_QUADS * FLOATS_PER_QUAD];
    private int batched;

    private Gl() {
        for (int i = 0; i < stack.length; i++) {
            stack[i] = new Matrix();
        }
    }

    /** Affine 2D matrix: x' = a*x + c*y + e, y' = b*x + d*y + f. */
    private static final class Matrix {
        double a = 1;
        double b;
        double c;
        double d = 1;
        double e;
        double f;

        void set(double a, double b, double c, double d, double e, double f) {
            this.a = a;
            this.b = b;
            this.c = c;
            this.d = d;
            this.e = e;
            this.f = f;
        }

        void copy(Matrix m) {
            set(m.a, m.b, m.c, m.d, m.e, m.f);
        }

        void multiply(double a2, double b2, double c2, double d2, double e2, double f2) {
            set(a * a2 + c * b2, b * a2 + d * b2, a * c2 + c * d2, b * c2 + d * d2,
                    a * e2 + c * f2 + e, b * e2 + d * f2 + f);
        }
    }

    private Matrix current() {
        return projectionMode ? projection : modelView;
    }

    void flush() {
        if (batched > 0) {
            if (drawing) {
                Platform.get().drawQuads(texture, blendSource, blendDestination, batch, batched);
            }
            batched = 0;
        }
    }

    public int createTexture() {
        return Platform.get().createTexture();
    }

    public void uploadTexture(String image) {
        Platform.get().uploadTexture(texture, image);
    }

    @Override
    public void glBindTexture(int target, int id) {
        if (texture != id) {
            flush();
            texture = id;
        }
    }

    /**
     * Only the filter matters; wrapping is always clamped. The game sets "nearest" before it binds the texture it is
     * about to draw, so it really sets it on the texture drawn before. That quirk is kept: a texture is smooth the
     * very first time it is drawn and sharp from then on.
     */
    @Override
    public void glTexParameterf(int target, int name, float value) {
        if (name == GL_TEXTURE_MIN_FILTER && texture != 0) {
            boolean wanted = value != GL_NEAREST;
            if (smooth[texture] != wanted) {
                flush();
                smooth[texture] = wanted;
                Platform.get().setTextureFilter(texture, wanted);
            }
        }
    }

    @Override
    public void glBlendFunc(int source, int destination) {
        if (blendSource != source || blendDestination != destination) {
            flush();
            blendSource = source;
            blendDestination = destination;
        }
    }

    /** Every drawing in the game is the unit square with the whole texture, drawn as a strip of four corners. */
    @Override
    public void glDrawArrays(int mode, int first, int count) {
        if (mode != GL_TRIANGLE_STRIP || first != 0 || count != 4) {
            throw new IllegalArgumentException("The game only draws single quads");
        }
        if (!drawing) {
            return;
        }
        if (batched == BATCH_QUADS) {
            flush();
        }
        int at = batched * FLOATS_PER_QUAD;
        for (int corner = 0; corner < 4; corner++) {
            int u = corner & 1;
            int v = corner >> 1;
            double x = modelView.a * u + modelView.c * v + modelView.e;
            double y = modelView.b * u + modelView.d * v + modelView.f;
            batch[at++] = (float) (projection.a * x + projection.c * y + projection.e);
            batch[at++] = (float) (projection.b * x + projection.d * y + projection.f);
            batch[at++] = u;
            batch[at++] = v;
            batch[at++] = red;
            batch[at++] = green;
            batch[at++] = blue;
            batch[at++] = alpha;
        }
        batched++;
    }

    @Override
    public void glClear(int mask) {
        batched = 0;
        if (drawing) {
            Platform.get().clear(clearRed, clearGreen, clearBlue);
        }
    }

    @Override
    public void glClearColor(float red, float green, float blue, float alpha) {
        clearRed = red;
        clearGreen = green;
        clearBlue = blue;
    }

    /** OpenGL clamps colours to 0..1; some of the game's fades go outside for a frame. */
    @Override
    public void glColor4f(float red, float green, float blue, float alpha) {
        this.red = clamp(red);
        this.green = clamp(green);
        this.blue = clamp(blue);
        this.alpha = clamp(alpha);
    }

    private static float clamp(float value) {
        return Math.max(0, Math.min(1, value));
    }

    @Override
    public void glMatrixMode(int mode) {
        projectionMode = mode == GL_PROJECTION;
    }

    @Override
    public void glLoadIdentity() {
        current().set(1, 0, 0, 1, 0, 0);
    }

    @Override
    public void glOrthof(float left, float right, float bottom, float top, float near, float far) {
        double width = right - left;
        double height = top - bottom;
        current().multiply(2 / width, 0, 0, 2 / height, -(right + left) / width, -(top + bottom) / height);
    }

    @Override
    public void glPushMatrix() {
        stack[stackSize++].copy(current());
    }

    @Override
    public void glPopMatrix() {
        current().copy(stack[--stackSize]);
    }

    @Override
    public void glTranslatef(float x, float y, float z) {
        current().multiply(1, 0, 0, 1, x, y);
    }

    @Override
    public void glRotatef(float degrees, float x, float y, float z) {
        if (degrees != 0) {
            double angle = Math.toRadians(degrees);
            double sin = Math.sin(angle);
            double cos = Math.cos(angle);
            current().multiply(cos, sin, -sin, cos, 0, 0);
        }
    }

    @Override
    public void glScalef(float x, float y, float z) {
        current().multiply(x, 0, 0, y, 0, 0);
    }

    // The page sizes the picture; blending is always on, and the alpha test the game enables lets everything pass.

    @Override
    public void glViewport(int x, int y, int width, int height) {
    }

    @Override
    public void glEnable(int capability) {
    }

    @Override
    public void glDisable(int capability) {
    }

    @Override
    public void glEnableClientState(int array) {
    }

    @Override
    public void glVertexPointer(int size, int type, int stride, Buffer pointer) {
    }

    @Override
    public void glTexCoordPointer(int size, int type, int stride, Buffer pointer) {
    }
}
