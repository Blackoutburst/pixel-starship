package Entity;

import java.util.*;
import org.newdawn.slick.opengl.*;
import Game.*;
import org.lwjgl.opengl.*;
import Graphics.*;

public class UltimatePower extends Entity
{
    Random rand;
    PlaySound sound;
    
    public UltimatePower(final Texture texture, final int x, final int y, final int w, final int h, final boolean remove, final int initialX, final int initialY, final int xo, final int yo, final boolean dead, final int timer, final int time) {
        super(texture, x, y, w, h, remove, initialX, initialY, xo, yo, dead, timer, time);
        this.rand = new Random();
        this.sound = new PlaySound();
    }
    
    public void update() {
        if ((EntityPlayer.up >= 6 || IA.up >= 6) && EntityPlayer.xc + EntityPlayer.wc > this.x && EntityPlayer.xc < this.x + this.w && EntityPlayer.yc + EntityPlayer.hc > this.y && EntityPlayer.yc < this.y + this.h) {
            if (!SoundButton.mute) {
                this.sound.play(PlaySound.ultimatePower);
            }
            EntityPlayer.up = 7;
            IA.up = 7;
            this.dead = true;
            ++this.xo;
            this.initialX = this.x;
            this.initialY = this.y;
            this.x += this.rand.nextInt(100001) + 300000;
            this.y = (float)this.rand.nextInt(Display.getHeight() - 50);
            IA.distanceMin = -1.0f;
        }
        if ((EntityPlayer.up >= 6 || IA.up >= 6) && IA.xc + IA.wc > this.x && IA.xc < this.x + this.w && IA.yc + IA.hc > this.y && IA.yc < this.y + this.h) {
            if (!SoundButton.mute) {
                this.sound.play(PlaySound.ultimatePower);
            }
            EntityPlayer.up = 7;
            IA.up = 7;
            this.dead = true;
            ++this.xo;
            this.initialX = this.x;
            this.initialY = this.y;
            this.x += this.rand.nextInt(100001) + 300000;
            this.y = (float)this.rand.nextInt(Display.getHeight() - 50);
            IA.distanceMin = -1.0f;
        }
        if (this.x < -Camera.scrollX) {
            this.x += this.rand.nextInt(5001) + 15000;
            this.y = (float)this.rand.nextInt(Display.getHeight() - 50);
            IA.distanceMin = -1.0f;
        }
        if (!this.dead) {
            ++this.time;
            if (this.time > 25) {
                this.time = 0;
                if (this.xo == 0) {
                    ++this.xo;
                }
                else {
                    --this.xo;
                }
            }
        }
        if (this.dead) {
            ++this.timer;
            if (this.timer > 5) {
                ++this.xo;
                if (this.xo == 3) {
                    this.xo = 0;
                    ++this.yo;
                    this.timer = 0;
                }
            }
            if (this.yo == 3) {
                this.dead = false;
                this.xo = 0;
                this.yo = 0;
                this.timer = 0;
            }
        }
    }
    
    public void render() {
        this.texture.bind();
        GL11.glTexParameteri(3553, 10241, 9728);
        GL11.glTexParameteri(3553, 10240, 9728);
        if (IA.up >= 6 || EntityPlayer.up >= 6) {
            Quads.QuadM(this.x, this.y, this.w, this.h, Colors.white, 4.0f, this.xo, 0, 0.0f);
        }
        else {
            Quads.QuadM(this.x, this.y, this.w, this.h, Colors.black, 4.0f, this.xo, 0, 0.0f);
        }
        if (this.dead) {
            Quads.QuadM(this.initialX, this.initialY, this.w, this.h, Colors.white, 4.0f, this.xo, this.yo, 0.0f);
        }
    }
    
    @Override
    protected void light() {
        if (LightButton.light == 1) {
            GL11.glBlendFunc(770, 1);
            TextureLoader.light.bind();
            GL11.glTexParameteri(3553, 10241, 9728);
            GL11.glTexParameteri(3553, 10240, 9728);
            Quads.QuadS(this.x + this.w / 2.0f - 99.0f, this.y + this.h / 2.0f - 99.0f, 100.0f, 100.0f, Colors.pink, 0.0f);
            Quads.QuadS(this.x + this.w / 2.0f - 1.0f, this.y + this.h / 2.0f - 99.0f, 100.0f, 100.0f, Colors.pink, 90.0f);
            Quads.QuadS(this.x + this.w / 2.0f - 1.0f, this.y + this.h / 2.0f - 1.0f, 100.0f, 100.0f, Colors.pink, 180.0f);
            Quads.QuadS(this.x + this.w / 2.0f - 99.0f, this.y + this.h / 2.0f - 1.0f, 100.0f, 100.0f, Colors.pink, 270.0f);
            GL11.glBlendFunc(770, 771);
        }
        else if (LightButton.light == 2) {
            GL11.glBlendFunc(770, 1);
            TextureLoader.light2.bind();
            float sizes = 500.0f;
            for (int i = 0; i < 10; ++i) {
                Quads.QuadS(this.x + this.w / 2.0f - sizes / 2.0f, this.y + this.h / 2.0f - sizes / 2.0f, sizes, sizes, new float[] { 1.0f, 0.0f, 1.0f, 0.1f }, 0.0f);
                sizes /= 1.4f;
            }
        }
        else if (LightButton.light == 3) {
            LightManager.render(this.x + this.w / 2.0f, this.y + this.h / 2.0f, 1.0f, 0.0f, 1.0f);
        }
    }
}
