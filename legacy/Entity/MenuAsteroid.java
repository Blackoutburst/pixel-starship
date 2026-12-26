package Entity;

import java.util.*;
import org.newdawn.slick.opengl.*;
import org.lwjgl.opengl.*;
import Graphics.*;

public class MenuAsteroid extends Entity
{
    Random rand;
    int r;
    
    public MenuAsteroid(final Texture texture, final int x, final int y, final int w, final int h, final float[] color, final boolean remove, final int hp, final int initialHp, final int rotation, final int initialX, final int initialY, final int xo, final int yo, final boolean dead, final int timer, final int xa, final int ya) {
        super(texture, x, y, w, h, color, remove, hp, initialHp, rotation, initialX, initialY, xo, yo, dead, timer, xa, ya);
        this.rand = new Random();
    }
    
    public void update() {
        this.x += this.xa;
        this.y += this.ya;
        if (this.y + this.h < 0.0f) {
            this.y = (float)Display.getHeight();
        }
        if (this.x + this.w < 0.0f) {
            this.x = (float)Display.getWidth();
        }
        if (this.x > Display.getWidth()) {
            this.x = 0.0f - this.w;
        }
        if (this.y > Display.getHeight()) {
            this.y = 0.0f - this.h;
        }
        this.r += (int)this.rotation;
    }
    
    public void render() {
        this.texture.bind();
        GL11.glTexParameteri(3553, 10241, 9728);
        GL11.glTexParameteri(3553, 10240, 9728);
        Quads.QuadM(this.x, this.y, this.w, this.h, Colors.white, 8.0f, this.xo, 0, (float)this.r);
    }
    
    @Override
    protected void light() {
    }
}
