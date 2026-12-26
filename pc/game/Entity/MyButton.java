package Entity;

import org.newdawn.slick.opengl.Texture;

/** Replaces legacy/Entity/MyButton.java, the menu's link to a web page (it needs java.awt). */
public class MyButton extends Entity {
    public MyButton(Texture texture, float x, float y, float w, float h, float[] color, boolean remove, float rotation) {
        super(texture, x, y, w, h, color, remove, rotation);
    }

    @Override
    protected void update() {
    }

    @Override
    protected void render() {
    }

    @Override
    protected void light() {
    }
}
