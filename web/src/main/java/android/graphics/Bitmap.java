package android.graphics;

/** Android stand-in: a drawable the page has already loaded. */
public class Bitmap {
    public final String name;
    private final int width;
    private final int height;

    Bitmap(String name, int width, int height) {
        this.name = name;
        this.width = width;
        this.height = height;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public void recycle() {
    }
}
