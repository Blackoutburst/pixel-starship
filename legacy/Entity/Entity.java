package Entity;

import org.newdawn.slick.opengl.*;

public abstract class Entity
{
    protected Texture texture;
    protected float x;
    protected float y;
    protected float w;
    protected float h;
    protected float[] color;
    protected boolean remove;
    protected float rotation;
    protected int hp;
    protected boolean dead;
    protected int initialHp;
    protected int xo;
    protected int yo;
    protected float initialX;
    protected float initialY;
    protected int timer;
    protected int time;
    protected int xa;
    protected int ya;
    
    public Entity(final Texture texture, final float x, final float y, final float w, final float h, final float[] color, final boolean remove, final float rotation) {
        this.texture = texture;
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        this.color = color;
        this.remove = remove;
        this.rotation = rotation;
    }
    
    public Entity(final Texture texture, final int x, final int y, final int w, final int h, final float[] color, final boolean remove, final int hp, final int initialHp, final int rotation, final int initialX, final int initialY, final int xo, final int yo, final boolean dead, final int timer, final int xa, final int ya) {
        this.texture = texture;
        this.x = (float)x;
        this.y = (float)y;
        this.w = (float)w;
        this.h = (float)h;
        this.color = color;
        this.remove = remove;
        this.hp = hp;
        this.initialHp = initialHp;
        this.rotation = (float)rotation;
        this.initialX = (float)initialX;
        this.initialY = (float)initialY;
        this.xo = xo;
        this.yo = yo;
        this.dead = dead;
        this.timer = timer;
        this.xa = xa;
        this.ya = ya;
    }
    
    public Entity(final Texture texture, final int x, final int y, final int w, final int h, final boolean remove, final int initialX, final int initialY, final int xo, final int yo, final boolean dead, final int timer, final int time) {
        this.texture = texture;
        this.x = (float)x;
        this.y = (float)y;
        this.w = (float)w;
        this.h = (float)h;
        this.remove = remove;
        this.initialX = (float)initialX;
        this.initialY = (float)initialY;
        this.xo = xo;
        this.yo = yo;
        this.dead = dead;
        this.timer = timer;
        this.time = time;
    }
    
    public Entity(final Texture texture, final float x, final float y, final float w, final float h, final boolean remove, final int xo, final int yo) {
        this.texture = texture;
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        this.remove = remove;
        this.xo = xo;
        this.yo = yo;
    }
    
    protected abstract void update();
    
    protected abstract void render();
    
    protected abstract void light();
}
