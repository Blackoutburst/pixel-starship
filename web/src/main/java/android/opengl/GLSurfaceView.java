package android.opengl;

import android.content.Context;
import android.content.res.Resources;
import android.util.AttributeSet;
import android.view.MotionEvent;
import java.util.ArrayList;
import java.util.List;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;
import web.Gl;

/** Android stand-in. Android's render thread becomes calls from the page's game loop. */
public class GLSurfaceView {
    public interface Renderer {
        void onSurfaceCreated(GL10 gl, EGLConfig config);

        void onSurfaceChanged(GL10 gl, int width, int height);

        void onDrawFrame(GL10 gl);
    }

    private final Context context;
    private final List<Runnable> queue = new ArrayList<>();
    private Renderer renderer;

    public GLSurfaceView(Context context, AttributeSet attributes) {
        this.context = context;
    }

    public final Context getContext() {
        return context;
    }

    public Resources getResources() {
        return context.getResources();
    }

    public void setEGLConfigChooser(int red, int green, int blue, int alpha, int depth, int stencil) {
    }

    public void setRenderer(Renderer renderer) {
        this.renderer = renderer;
    }

    public void queueEvent(Runnable event) {
        queue.add(event);
    }

    public boolean onTouchEvent(MotionEvent event) {
        return false;
    }

    public void createSurface(int width, int height) {
        renderer.onSurfaceCreated(Gl.INSTANCE, null);
        renderer.onSurfaceChanged(Gl.INSTANCE, width, height);
    }

    /** Android's render thread runs the queued events between two frames. */
    public void runQueue() {
        List<Runnable> events = new ArrayList<>(queue);
        queue.clear();
        for (Runnable event : events) {
            event.run();
        }
    }

    public void drawFrame() {
        renderer.onDrawFrame(Gl.INSTANCE);
    }
}
