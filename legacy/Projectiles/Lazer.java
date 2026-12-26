package Projectiles;

import org.newdawn.slick.opengl.*;
import Math.*;
import Game.*;
import org.lwjgl.opengl.*;
import Entity.*;
import Graphics.*;

public class Lazer extends Projectile
{
    public Lazer(final Texture texture, final float x, final float y, final float w, final float h, final boolean remove, final float[] color, final float rotation, final Vector2f direction) {
        super(texture, x, y, w, h, remove, color, rotation, direction);
    }
    
    @Override
    protected void update() {
        if (EntityPlayer.up == 7) {
            this.x += this.direction.x * 70.0f;
            this.y += this.direction.y * 70.0f;
        }
        else {
            this.x += this.direction.x * 60.0f;
            this.y += this.direction.y * 60.0f;
        }
        if (this.x > -Camera.scrollX + Display.getWidth()) {
            this.remove = true;
        }
        if (EntityPlayer.up < 7) {
            if (this.y + this.h < 0.0f) {
                this.remove = true;
            }
            if (this.y > Display.getHeight()) {
                this.remove = true;
            }
        }
        if (EntityPlayer.up == 7) {
            if (this.y <= 0.0f) {
                final float yd = (float)Math.sin(Math.toRadians(-this.rotation));
                this.direction.y = yd;
                this.rotation = -this.rotation;
            }
            if (this.y >= Display.getHeight() - this.h) {
                final float yd = (float)Math.sin(Math.toRadians(-this.rotation));
                this.direction.y = yd;
                this.rotation = -this.rotation;
            }
        }
    }
    
    @Override
    protected void render() {
        this.texture.bind();
        GL11.glTexParameteri(3553, 10241, 9728);
        GL11.glTexParameteri(3553, 10240, 9728);
        Quads.QuadS(this.x, this.y, this.w, this.h, this.color, this.rotation);
    }
    
    @Override
    protected void light() {
        if (EntityPlayer.up < 6) {
            if (LightButton.light == 1) {
                GL11.glBlendFunc(770, 1);
                TextureLoader.light.bind();
                GL11.glTexParameteri(3553, 10241, 9728);
                GL11.glTexParameteri(3553, 10240, 9728);
                Quads.QuadS(this.x + this.w / 2.0f - 49.0f, this.y + this.h / 2.0f - 49.0f, 50.0f, 50.0f, this.color, 0.0f);
                Quads.QuadS(this.x + this.w / 2.0f - 1.0f, this.y + this.h / 2.0f - 49.0f, 50.0f, 50.0f, this.color, 90.0f);
                Quads.QuadS(this.x + this.w / 2.0f - 1.0f, this.y + this.h / 2.0f - 1.0f, 50.0f, 50.0f, this.color, 180.0f);
                Quads.QuadS(this.x + this.w / 2.0f - 49.0f, this.y + this.h / 2.0f - 1.0f, 50.0f, 50.0f, this.color, 270.0f);
                GL11.glBlendFunc(770, 771);
            }
            else if (LightButton.light == 2) {
                GL11.glBlendFunc(770, 1);
                TextureLoader.light2.bind();
                float sizes = 300.0f;
                for (int i = 0; i < 10; ++i) {
                    Quads.QuadS(this.x + this.w / 2.0f - sizes / 2.0f, this.y + this.h / 2.0f - sizes / 2.0f, sizes, sizes, new float[] { 0.0f, 1.0f, 1.0f, 0.1f }, 0.0f);
                    sizes /= 1.4f;
                }
            }
            else if (LightButton.light == 3) {
                LightManager.render(this.x + this.w / 2.0f, this.y + this.h / 2.0f, 0.0f, 0.25f, 0.25f);
            }
        }
        else if (EntityPlayer.up == 6) {
            if (LightButton.light == 1) {
                GL11.glBlendFunc(770, 1);
                TextureLoader.light.bind();
                GL11.glTexParameteri(3553, 10241, 9728);
                GL11.glTexParameteri(3553, 10240, 9728);
                Quads.QuadS(this.x + this.w / 2.0f - 59.0f, this.y + this.h / 2.0f - 59.0f, 60.0f, 60.0f, Colors.gold, 0.0f);
                Quads.QuadS(this.x + this.w / 2.0f - 1.0f, this.y + this.h / 2.0f - 59.0f, 60.0f, 60.0f, Colors.gold, 90.0f);
                Quads.QuadS(this.x + this.w / 2.0f - 1.0f, this.y + this.h / 2.0f - 1.0f, 60.0f, 60.0f, Colors.gold, 180.0f);
                Quads.QuadS(this.x + this.w / 2.0f - 59.0f, this.y + this.h / 2.0f - 1.0f, 60.0f, 60.0f, Colors.gold, 270.0f);
                GL11.glBlendFunc(770, 771);
            }
            else if (LightButton.light == 2) {
                GL11.glBlendFunc(770, 1);
                TextureLoader.light2.bind();
                float sizes = 300.0f;
                for (int i = 0; i < 10; ++i) {
                    Quads.QuadS(this.x + this.w / 2.0f - sizes / 2.0f, this.y + this.h / 2.0f - sizes / 2.0f, sizes, sizes, new float[] { 1.0f, 1.0f, 0.2f, 0.1f }, 0.0f);
                    sizes /= 1.4f;
                }
            }
            else if (LightButton.light == 3) {
                LightManager.render(this.x + this.w / 2.0f, this.y + this.h / 2.0f, 0.25f, 0.25f, 0.125f);
            }
        }
        else if (EntityPlayer.up == 7) {
            if (LightButton.light == 1) {
                GL11.glBlendFunc(770, 1);
                TextureLoader.light.bind();
                GL11.glTexParameteri(3553, 10241, 9728);
                GL11.glTexParameteri(3553, 10240, 9728);
                Quads.QuadS(this.x + this.w / 2.0f - 69.0f, this.y + this.h / 2.0f - 69.0f, 70.0f, 70.0f, Colors.pink, 0.0f);
                Quads.QuadS(this.x + this.w / 2.0f - 1.0f, this.y + this.h / 2.0f - 69.0f, 70.0f, 70.0f, Colors.pink, 90.0f);
                Quads.QuadS(this.x + this.w / 2.0f - 1.0f, this.y + this.h / 2.0f - 1.0f, 70.0f, 70.0f, Colors.pink, 180.0f);
                Quads.QuadS(this.x + this.w / 2.0f - 69.0f, this.y + this.h / 2.0f - 1.0f, 70.0f, 70.0f, Colors.pink, 270.0f);
                GL11.glBlendFunc(770, 771);
            }
            else if (LightButton.light == 2) {
                GL11.glBlendFunc(770, 1);
                TextureLoader.light2.bind();
                float sizes = 300.0f;
                for (int i = 0; i < 10; ++i) {
                    Quads.QuadS(this.x + this.w / 2.0f - sizes / 2.0f, this.y + this.h / 2.0f - sizes / 2.0f, sizes, sizes, new float[] { 1.0f, 0.0f, 1.0f, 0.1f }, 0.0f);
                    sizes /= 1.4f;
                }
            }
            else if (LightButton.light == 3) {
                LightManager.render(this.x + this.w / 2.0f, this.y + this.h / 2.0f, 0.25f, 0.1f, 0.25f);
            }
        }
    }
}
