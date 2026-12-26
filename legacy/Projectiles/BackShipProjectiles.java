package Projectiles;

import org.newdawn.slick.opengl.*;
import Math.*;
import Game.*;
import org.lwjgl.opengl.*;
import Entity.*;
import Graphics.*;

public class BackShipProjectiles extends Projectile
{
    private int xa;
    
    public BackShipProjectiles(final Texture texture, final float x, final float y, final float w, final float h, final boolean remove, final float[] color, final float rotation, final Vector2f direction) {
        super(texture, x, y, w, h, remove, color, rotation, direction);
    }
    
    @Override
    protected void update() {
        this.xa += (int)(this.direction.x * 50.0f);
        this.y += this.direction.y * 50.0f;
        this.x = -Camera.scrollX + this.xa;
        if (this.x > -Camera.scrollX + Display.getWidth()) {
            this.remove = true;
        }
        if (this.y + this.h < 0.0f) {
            this.remove = true;
        }
        if (this.y > Display.getHeight()) {
            this.remove = true;
        }
        if (EntityPlayer.xc + EntityPlayer.wc / 4.0f * 3.0f > this.x && EntityPlayer.xc + EntityPlayer.hc / 4.0f < this.x + this.w && EntityPlayer.yc + EntityPlayer.wc / 4.0f * 3.0f > this.y && EntityPlayer.yc + EntityPlayer.hc / 4.0f < this.y + this.h) {
            if (EntityPlayer.shield == 0) {
                EntityPlayer.dead = true;
                IA.dead = true;
            }
            else {
                --EntityPlayer.shield;
            }
        }
        if (IA.xc + IA.wc / 4.0f * 3.0f > this.x && IA.xc + IA.hc / 4.0f < this.x + this.w && IA.yc + IA.wc / 4.0f * 3.0f > this.y && IA.yc + IA.hc / 4.0f < this.y + this.h) {
            if (IA.shield == 0) {
                IA.dead = true;
                EntityPlayer.dead = true;
            }
            else {
                --IA.shield;
            }
        }
    }
    
    @Override
    protected void render() {
        this.texture.bind();
        GL11.glTexParameteri(3553, 10241, 9728);
        GL11.glTexParameteri(3553, 10240, 9728);
        Quads.QuadS(this.x - this.w * 2.0f, this.y - this.h * 2.0f, this.w * 6.0f, this.h * 5.0f, Colors.white, this.rotation);
    }
    
    @Override
    protected void light() {
        if (LightButton.light == 1) {
            GL11.glBlendFunc(770, 1);
            TextureLoader.light.bind();
            GL11.glTexParameteri(3553, 10241, 9728);
            GL11.glTexParameteri(3553, 10240, 9728);
            Quads.QuadS(this.x + this.w / 2.0f - 100.0f, this.y + this.h / 2.0f - 100.0f, 100.0f, 100.0f, Colors.red, 0.0f);
            Quads.QuadS(this.x + this.w / 2.0f, this.y + this.h / 2.0f - 100.0f, 100.0f, 100.0f, Colors.red, 90.0f);
            Quads.QuadS(this.x + this.w / 2.0f, this.y + this.h / 2.0f, 100.0f, 100.0f, Colors.red, 180.0f);
            Quads.QuadS(this.x + this.w / 2.0f - 100.0f, this.y + this.h / 2.0f, 100.0f, 100.0f, Colors.red, 270.0f);
            GL11.glBlendFunc(770, 771);
        }
        else if (LightButton.light == 2) {
            GL11.glBlendFunc(770, 1);
            TextureLoader.light2.bind();
            float sizes = 300.0f;
            for (int i = 0; i < 10; ++i) {
                Quads.QuadS(this.x + this.w / 2.0f - sizes / 2.0f, this.y + this.h / 2.0f - sizes / 2.0f, sizes, sizes, new float[] { 1.0f, 0.0f, 0.0f, 0.1f }, 0.0f);
                sizes /= 1.4f;
            }
        }
        else if (LightButton.light == 3) {
            LightManager.render(this.x + this.w / 2.0f, this.y + this.h / 2.0f, 0.2f, 0.0f, 0.0f);
        }
    }
}
