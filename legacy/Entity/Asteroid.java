package Entity;

import org.newdawn.slick.opengl.*;
import Projectiles.*;
import Game.*;
import java.util.*;
import org.lwjgl.opengl.*;
import Graphics.*;

public class Asteroid extends Entity
{
    Random rand;
    PlaySound sound;
    int r;
    
    public Asteroid(final Texture texture, final int x, final int y, final int w, final int h, final float[] color, final boolean remove, final int hp, final int initialHp, final int rotation, final int initialX, final int initialY, final int xo, final int yo, final boolean dead, final int timer, final int xa, final int ya) {
        super(texture, x, y, w, h, color, remove, hp, initialHp, rotation, initialX, initialY, xo, yo, dead, timer, xa, ya);
        this.rand = new Random();
        this.sound = new PlaySound();
    }
    
    public void update() {
        this.x += this.xa;
        this.y += this.ya;
        if (this.y + this.h < 0.0f) {
            this.y = (float)Display.getHeight();
        }
        if (this.y > Display.getHeight()) {
            this.y = 0.0f - this.h;
        }
        for (final Projectile p : ProjectilesManager.projectiles) {
            if (p.x + p.w > this.x && p.x < this.x + this.w && p.y + p.h > this.y && p.y < this.y + this.h && !p.remove) {
                ++EntityPlayer.score;
                if (EntityPlayer.up < 6) {
                    p.remove = true;
                }
                --this.hp;
                ++this.xo;
                if (this.hp > 0) {
                    continue;
                }
                this.xo = 0;
                this.dead = true;
                this.initialX = this.x;
                this.initialY = this.y;
                this.x += this.rand.nextInt(4651) + 2850;
                this.y = (float)this.rand.nextInt(Display.getHeight());
                this.hp = this.initialHp;
            }
        }
        for (final Projectile p : ProjectilesManager.projectilesIA) {
            if (p.x + p.w > this.x && p.x < this.x + this.w && p.y + p.h > this.y && p.y < this.y + this.h && !p.remove) {
                ++IA.score;
                if (IA.up < 6) {
                    p.remove = true;
                }
                --this.hp;
                ++this.xo;
                if (this.hp > 0) {
                    continue;
                }
                this.xo = 0;
                this.dead = true;
                this.initialX = this.x;
                this.initialY = this.y;
                this.x += this.rand.nextInt(4651) + 2850;
                this.y = (float)this.rand.nextInt(Display.getHeight());
                this.hp = this.initialHp;
            }
        }
        for (final Projectile p : ProjectilesManager.BSprojectiles) {
            if (p.x + p.w > this.x && p.x < this.x + this.w && p.y + p.h > this.y && p.y < this.y + this.h && !p.remove) {
                --this.hp;
                ++this.xo;
                if (this.hp > 0) {
                    continue;
                }
                this.xo = 0;
                this.dead = true;
                this.initialX = this.x;
                this.initialY = this.y;
                this.x += this.rand.nextInt(4651) + 2850;
                this.y = (float)this.rand.nextInt(Display.getHeight());
                this.hp = this.initialHp;
            }
        }
        if (EntityPlayer.xc + EntityPlayer.wc / 4.0f * 3.0f > this.x && EntityPlayer.xc + EntityPlayer.hc / 4.0f < this.x + this.w && EntityPlayer.yc + EntityPlayer.wc / 4.0f * 3.0f > this.y && EntityPlayer.yc + EntityPlayer.hc / 4.0f < this.y + this.h) {
            if (EntityPlayer.shield == 0) {
                EntityPlayer.dead = true;
                IA.dead = true;
                this.xo = 5;
            }
            else {
                this.initialX = this.x;
                this.initialY = this.y;
                this.xo = 0;
                this.x += this.rand.nextInt(4651) + 2850;
                this.y = (float)this.rand.nextInt(Display.getHeight());
                this.dead = true;
                --EntityPlayer.shield;
            }
        }
        if (IA.xc + IA.wc / 4.0f * 3.0f > this.x && IA.xc + IA.hc / 4.0f < this.x + this.w && IA.yc + IA.wc / 4.0f * 3.0f > this.y && IA.yc + IA.hc / 4.0f < this.y + this.h) {
            if (IA.shield == 0) {
                IA.dead = true;
                EntityPlayer.dead = true;
                this.xo = 5;
            }
            else {
                this.initialX = this.x;
                this.initialY = this.y;
                this.xo = 0;
                this.x += this.rand.nextInt(4651) + 2850;
                this.y = (float)this.rand.nextInt(Display.getHeight());
                this.dead = true;
                --IA.shield;
            }
        }
        if (this.x + this.w < -Camera.scrollX) {
            this.xo = 0;
            this.hp = this.initialHp;
            this.x += this.rand.nextInt(4651) + 2850;
            this.y = (float)this.rand.nextInt(Display.getHeight());
        }
        this.r += (int)this.rotation;
    }
    
    public void render() {
        if (this.x < -Camera.scrollX + Display.getWidth() && this.x + this.w > -Camera.scrollX) {
            this.texture.bind();
            GL11.glTexParameteri(3553, 10241, 9728);
            GL11.glTexParameteri(3553, 10240, 9728);
            Quads.QuadM(this.x, this.y, this.w, this.h, Colors.white, 8.0f, this.xo, 0, (float)this.r);
        }
        if (this.dead) {
            this.texture.bind();
            GL11.glTexParameteri(3553, 10241, 9728);
            GL11.glTexParameteri(3553, 10240, 9728);
            Quads.QuadM(this.initialX, this.initialY, this.w, this.h, Colors.white, 8.0f, 5, 0, (float)this.r);
            ++this.timer;
            if (this.timer > 200) {
                this.xo = 0;
                this.timer = 0;
                this.dead = false;
            }
        }
    }
    
    @Override
    protected void light() {
        if (this.xo == 3) {
            if (LightButton.light == 1) {
                GL11.glBlendFunc(770, 1);
                TextureLoader.light.bind();
                GL11.glTexParameteri(3553, 10241, 9728);
                GL11.glTexParameteri(3553, 10240, 9728);
                Quads.QuadS(this.x + this.w / 2.0f - 99.0f, this.y + this.h / 2.0f - 99.0f, 100.0f, 100.0f, Colors.orange, 0.0f);
                Quads.QuadS(this.x + this.w / 2.0f - 1.0f, this.y + this.h / 2.0f - 99.0f, 100.0f, 100.0f, Colors.orange, 90.0f);
                Quads.QuadS(this.x + this.w / 2.0f - 1.0f, this.y + this.h / 2.0f - 1.0f, 100.0f, 100.0f, Colors.orange, 180.0f);
                Quads.QuadS(this.x + this.w / 2.0f - 99.0f, this.y + this.h / 2.0f - 1.0f, 100.0f, 100.0f, Colors.orange, 270.0f);
                GL11.glBlendFunc(770, 771);
            }
            else if (LightButton.light == 2) {
                GL11.glBlendFunc(770, 1);
                TextureLoader.light2.bind();
                float sizes = 300.0f;
                for (int i = 0; i < 10; ++i) {
                    Quads.QuadS(this.x + this.w / 2.0f - sizes / 2.0f, this.y + this.h / 2.0f - sizes / 2.0f, sizes, sizes, new float[] { 1.0f, 0.5f, 0.0f, 0.1f }, 0.0f);
                    sizes /= 1.4f;
                }
            }
            else if (LightButton.light == 3) {
                LightManager.render(this.x + this.w / 2.0f, this.y + this.h / 2.0f, 0.5f, 0.25f, 0.0f);
            }
        }
        if (this.xo == 4) {
            if (LightButton.light == 1) {
                GL11.glBlendFunc(770, 1);
                TextureLoader.light.bind();
                GL11.glTexParameteri(3553, 10241, 9728);
                GL11.glTexParameteri(3553, 10240, 9728);
                Quads.QuadS(this.x + this.w / 2.0f - 99.0f, this.y + this.h / 2.0f - 99.0f, 100.0f, 100.0f, Colors.yellow, 0.0f);
                Quads.QuadS(this.x + this.w / 2.0f - 1.0f, this.y + this.h / 2.0f - 99.0f, 100.0f, 100.0f, Colors.yellow, 90.0f);
                Quads.QuadS(this.x + this.w / 2.0f - 1.0f, this.y + this.h / 2.0f - 1.0f, 100.0f, 100.0f, Colors.yellow, 180.0f);
                Quads.QuadS(this.x + this.w / 2.0f - 99.0f, this.y + this.h / 2.0f - 1.0f, 100.0f, 100.0f, Colors.yellow, 270.0f);
                GL11.glBlendFunc(770, 771);
            }
            else if (LightButton.light == 2) {
                GL11.glBlendFunc(770, 1);
                TextureLoader.light2.bind();
                float sizes = 400.0f;
                for (int i = 0; i < 10; ++i) {
                    Quads.QuadS(this.x + this.w / 2.0f - sizes / 2.0f, this.y + this.h / 2.0f - sizes / 2.0f, sizes, sizes, new float[] { 1.0f, 1.0f, 0.0f, 0.1f }, 0.0f);
                    sizes /= 1.4f;
                }
            }
            else if (LightButton.light == 3) {
                LightManager.render(this.x + this.w / 2.0f, this.y + this.h / 2.0f, 0.5f, 0.5f, 0.0f);
            }
        }
    }
}
