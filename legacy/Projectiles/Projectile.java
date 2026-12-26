package Projectiles;

import org.newdawn.slick.opengl.*;
import Math.*;

public abstract class Projectile
{
    public Texture texture;
    public float x;
    public float y;
    public float w;
    public float h;
    public boolean remove;
    public float[] color;
    public float rotation;
    public Vector2f direction;
    
    public Projectile(final Texture texture, final float x, final float y, final float w, final float h, final boolean remove, final float[] color, final float rotation) {
        this.texture = texture;
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        this.remove = remove;
        this.color = color;
        this.rotation = rotation;
    }
    
    public Projectile(final Texture texture, final float x, final float y, final float w, final float h, final boolean remove, final float[] color, final float rotation, final Vector2f direction) {
        this.texture = texture;
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        this.remove = remove;
        this.color = color;
        this.rotation = rotation;
        this.direction = direction;
    }
    
    protected abstract void update();
    
    protected abstract void render();
    
    protected abstract void light();
}
