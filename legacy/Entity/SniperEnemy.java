package Entity;

import Math.*;
import org.newdawn.slick.opengl.*;
import Game.*;
import Projectiles.*;
import java.util.*;
import org.lwjgl.opengl.*;
import Graphics.*;

public class SniperEnemy extends Entity
{
    private long shootTime;
    private int respawnTime;
    private Vector2f LockPosition;
    private boolean bounce;
    private float r;
    PlaySound sound;
    Random rand;
    
    public SniperEnemy(final Texture texture, final int x, final int y, final int w, final int h, final float[] color, final boolean remove, final int hp, final int initialHp, final int rotation, final int initialX, final int initialY, final int xo, final int yo, final boolean dead, final int timer, final int xa, final int ya) {
        super(texture, x, y, w, h, color, remove, hp, initialHp, rotation, initialX, initialY, xo, yo, dead, timer, xa, ya);
        this.sound = new PlaySound();
        this.rand = new Random();
        this.LockPosition = new Vector2f(0.0f, 0.0f);
    }
    
    public long getTime() {
        return System.nanoTime() / 1000000L;
    }
    
    @Override
    protected void update() {
        if (!this.bounce) {
            this.y += 5.0f;
        }
        else {
            this.y -= 5.0f;
        }
        if (this.y + this.h > Display.getHeight()) {
            this.bounce = true;
        }
        if (this.y < 0.0f) {
            this.bounce = false;
        }
        if (this.getTime() - this.shootTime > 1000L) {
            this.shootTime += 1000L;
        }
        if (EntityPlayer.score < 2000) {
            this.respawnTime = 100000;
        }
        else {
            this.respawnTime = 20000;
        }
        for (final Projectile p : ProjectilesManager.projectiles) {
            if (p.x + p.w > this.x && p.x < this.x + this.w && p.y + p.h > this.y && p.y < this.y + this.h && !p.remove) {
                ++EntityPlayer.score;
                if (EntityPlayer.up < 6) {
                    p.remove = true;
                }
                --this.hp;
                ++this.xo;
                if (this.hp <= 0) {
                    if (!SoundButton.mute) {
                        this.sound.play(PlaySound.explosion);
                    }
                    this.xo = 0;
                    this.dead = true;
                    this.initialX = this.x;
                    this.initialY = this.y;
                    this.x += this.rand.nextInt(this.respawnTime - this.respawnTime / 2 + 1) + this.respawnTime / 2;
                    this.y = (float)this.rand.nextInt(Display.getHeight());
                    this.hp = this.initialHp;
                }
                else {
                    if (SoundButton.mute) {
                        continue;
                    }
                    this.sound.play(PlaySound.hit);
                }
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
                if (this.hp <= 0) {
                    if (!SoundButton.mute) {
                        this.sound.play(PlaySound.explosion);
                    }
                    this.xo = 0;
                    this.dead = true;
                    this.initialX = this.x;
                    this.initialY = this.y;
                    this.x += this.rand.nextInt(this.respawnTime - this.respawnTime / 2 + 1) + this.respawnTime / 2;
                    this.y = (float)this.rand.nextInt(Display.getHeight());
                    this.hp = this.initialHp;
                }
                else {
                    if (SoundButton.mute) {
                        continue;
                    }
                    this.sound.play(PlaySound.hit);
                }
            }
        }
        for (final Projectile p : ProjectilesManager.BSprojectiles) {
            if (p.x + p.w > this.x && p.x < this.x + this.w && p.y + p.h > this.y && p.y < this.y + this.h && !p.remove) {
                --this.hp;
                ++this.xo;
                if (this.hp <= 0) {
                    if (!SoundButton.mute) {
                        this.sound.play(PlaySound.explosion);
                    }
                    this.xo = 0;
                    this.dead = true;
                    this.initialX = this.x;
                    this.initialY = this.y;
                    this.x += this.rand.nextInt(this.respawnTime - this.respawnTime / 2 + 1) + this.respawnTime / 2;
                    this.y = (float)this.rand.nextInt(Display.getHeight());
                    this.hp = this.initialHp;
                }
                else {
                    if (SoundButton.mute) {
                        continue;
                    }
                    this.sound.play(PlaySound.hit);
                }
            }
        }
        if (this.x + this.w < -Camera.scrollX + Display.getWidth()) {
            this.x = -Camera.scrollX + Display.getWidth() - this.w;
            if (EntityManager.Extra) {
                if (this.shootTime > 50000L) {
                    this.LockPosition.set(-Camera.scrollX + EntityPlayer.xac + EntityPlayer.wc / 2.0f - (this.x + this.w / 2.0f - 10.0f), EntityPlayer.yc + EntityPlayer.hc / 2.0f - (this.y + this.h / 2.0f - 10.0f)).normalize();
                    this.r = -(float)Math.toDegrees(Math.atan2(this.LockPosition.x, this.LockPosition.y)) + 90.0f;
                    ProjectilesManager.Eprojectiles.add(new Bullet(TextureLoader.projectile, this.x + this.w / 2.0f - 10.0f, this.y + this.h / 2.0f - 10.0f, 20.0f, 20.0f, false, Colors.white, this.r, new Vector2f(this.LockPosition.x * 3.0f, this.LockPosition.y * 3.0f)));
                }
                if (this.shootTime > 70000L) {
                    this.shootTime = 0L;
                }
            }
            else {
                if (this.shootTime > 200000L) {
                    this.LockPosition.set(-Camera.scrollX + EntityPlayer.xac + EntityPlayer.wc / 2.0f - (this.x + this.w / 2.0f - 10.0f), EntityPlayer.yc + EntityPlayer.hc / 2.0f - (this.y + this.h / 2.0f - 10.0f)).normalize();
                    this.r = -(float)Math.toDegrees(Math.atan2(this.LockPosition.x, this.LockPosition.y)) + 90.0f;
                    ProjectilesManager.Eprojectiles.add(new Bullet(TextureLoader.projectile, this.x + this.w / 2.0f - 10.0f, this.y + this.h / 2.0f - 10.0f, 20.0f, 20.0f, false, Colors.white, this.r, new Vector2f(this.LockPosition.x, this.LockPosition.y)));
                }
                if (this.shootTime > 205000L) {
                    this.shootTime = 0L;
                }
            }
        }
    }
    
    @Override
    protected void render() {
        if (this.x < -Camera.scrollX + Display.getWidth() && this.x + this.w > -Camera.scrollX) {
            this.texture.bind();
            GL11.glTexParameteri(3553, 10241, 9728);
            GL11.glTexParameteri(3553, 10240, 9728);
            Quads.QuadM(this.x, this.y, this.w, this.h, Colors.white, 8.0f, this.xo, 0, 180.0f);
        }
        if (this.dead) {
            this.texture.bind();
            GL11.glTexParameteri(3553, 10241, 9728);
            GL11.glTexParameteri(3553, 10240, 9728);
            Quads.QuadM(this.initialX, this.initialY, this.w, this.h, Colors.white, 8.0f, 5, 0, 180.0f);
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
    }
}
