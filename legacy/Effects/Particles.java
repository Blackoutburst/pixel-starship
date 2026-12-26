package Effects;

import org.newdawn.slick.opengl.*;

public abstract class Particles
{
    protected Texture texture;
    protected float x;
    protected float y;
    protected float w;
    protected float h;
    protected boolean remove;
    protected float[] color;
    protected float alpha;
    
    public Particles(final Texture texture, final float x, final float y, final float w, final float h, final boolean remove, final float[] color, final float alpha) {
        this.texture = texture;
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        this.remove = remove;
        this.color = color;
        this.alpha = alpha;
    }
    
    protected abstract void update();
    
    protected abstract void render();
}
