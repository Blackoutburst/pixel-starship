package Effects;

import org.newdawn.slick.opengl.*;
import Game.*;
import org.lwjgl.opengl.*;
import Graphics.*;

public class JParticles extends Particles
{
    float[] Colour;
    
    public JParticles(final Texture texture, final float x, final float y, final float w, final float h, final boolean remove, final float[] color, final float alpha) {
        super(texture, x, y, w, h, remove, color, alpha);
        this.Colour = new float[] { this.color[0], this.color[1], this.color[2], this.alpha };
    }
    
    public void update() {
        this.alpha -= 0.03f;
        this.Colour = new float[] { this.color[0], this.color[1], this.color[2], this.alpha };
        if (this.x + this.w < -Camera.scrollX) {
            this.remove = true;
        }
    }
    
    public void render() {
        this.texture.bind();
        GL11.glTexParameteri(3553, 10241, 9728);
        GL11.glTexParameteri(3553, 10240, 9728);
        Quads.QuadS(this.x, this.y, this.w, this.h, this.Colour, 0.0f);
    }
}
