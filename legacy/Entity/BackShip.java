package Entity;

import Math.*;
import org.newdawn.slick.opengl.*;
import Projectiles.*;
import Game.*;
import org.lwjgl.opengl.*;
import Graphics.*;

public class BackShip extends Entity
{
    private int xa;
    private int p;
    private float r;
    PlaySound sound;
    public static boolean aim;
    public static boolean lock;
    public static boolean shoot;
    private long shootTime;
    private Vector2f LockPosition;
    
    static {
        BackShip.aim = false;
        BackShip.lock = false;
        BackShip.shoot = false;
    }
    
    public BackShip(final Texture texture, final float x, final float y, final float w, final float h, final boolean remove, final int xo, final int yo) {
        super(texture, x, y, w, h, remove, xo, yo);
        this.sound = new PlaySound();
        this.LockPosition = new Vector2f(0.0f, 0.0f);
    }
    
    public long getTime() {
        return System.nanoTime() / 1000000L;
    }
    
    public void update() {
        if (EntityManager.Extra) {
            if (EntityPlayer.xc > 50500.0f && this.getTime() - this.shootTime > 1000L) {
                this.shootTime += 1000L;
            }
            if (!EntityPlayer.dead) {
                if (this.shootTime > 266666L && this.shootTime < 300000L) {
                    BackShip.aim = true;
                }
                if (this.shootTime > 366666L && this.shootTime < 368333L) {
                    BackShip.aim = false;
                    BackShip.lock = true;
                }
                if (this.shootTime > 266666L && this.shootTime < 273333L) {
                    this.xo = 1;
                }
                if (this.shootTime > 273333L && this.shootTime < 280000L) {
                    this.xo = 2;
                }
                if (this.shootTime > 280000L && this.shootTime < 286666L) {
                    this.xo = 3;
                }
                if (this.shootTime > 286666L && this.shootTime < 293333L) {
                    this.xo = 4;
                }
                if (this.shootTime > 293333L && this.shootTime < 300000L) {
                    this.xo = 5;
                }
                if (this.shootTime > 300000L && this.shootTime < 306666L) {
                    this.xo = 6;
                }
                if (this.shootTime > 306666L && this.shootTime < 313333L) {
                    this.xo = 7;
                }
                if (this.shootTime > 313333L && this.shootTime < 320000L) {
                    this.xo = 0;
                    this.yo = 1;
                }
                if (this.shootTime > 320000L && this.shootTime < 326666L) {
                    this.xo = 1;
                }
                if (this.shootTime > 326666L && this.shootTime < 333333L) {
                    this.xo = 2;
                }
                if (this.shootTime > 333333L && this.shootTime < 340000L) {
                    this.xo = 3;
                }
                if (this.shootTime > 340000L && this.shootTime < 346666L) {
                    this.xo = 4;
                }
                if (this.shootTime > 346666L && this.shootTime < 353333L) {
                    this.xo = 5;
                }
                if (this.shootTime > 400000L && this.shootTime < 416666L) {
                    EntityPlayer.alpha -= 0.2f;
                }
                if (this.shootTime > 433333L) {
                    if (!SoundButton.mute && !BackShip.shoot) {
                        BackShip.shoot = true;
                        this.sound.play(PlaySound.backShip);
                    }
                    this.LockPosition.set(EntityPlayer.xl + EntityPlayer.wc / 2.0f - (this.w - 25.0f), EntityPlayer.yl + EntityPlayer.hc / 2.0f - this.h / 8.0f).normalize();
                    this.r = -(float)Math.toDegrees(Math.atan2(this.LockPosition.x, this.LockPosition.y)) + 90.0f;
                    ProjectilesManager.BSprojectiles.add(new BackShipProjectiles(TextureLoader.backshipLazer, this.w - 25.0f, this.h / 8.0f, 50.0f, 10.0f, false, Colors.red, this.r, new Vector2f(this.LockPosition.x, this.LockPosition.y)));
                    this.LockPosition.set(EntityPlayer.xl + EntityPlayer.wc / 2.0f - (this.w - 25.0f), EntityPlayer.yl + EntityPlayer.hc / 2.0f - (this.h / 2.0f - this.h / 8.0f) - 5.0f).normalize();
                    this.r = -(float)Math.toDegrees(Math.atan2(this.LockPosition.x, this.LockPosition.y)) + 90.0f;
                    ProjectilesManager.BSprojectiles.add(new BackShipProjectiles(TextureLoader.backshipLazer, this.w - 25.0f, this.h / 2.0f - this.h / 8.0f - 5.0f, 50.0f, 10.0f, false, Colors.red, this.r, new Vector2f(this.LockPosition.x, this.LockPosition.y)));
                    this.LockPosition.set(EntityPlayer.xl + EntityPlayer.wc / 2.0f - (this.w - 25.0f), EntityPlayer.yl + EntityPlayer.hc / 2.0f - (this.h / 2.0f + this.h / 8.0f) + 5.0f).normalize();
                    this.r = -(float)Math.toDegrees(Math.atan2(this.LockPosition.x, this.LockPosition.y)) + 90.0f;
                    ProjectilesManager.BSprojectiles.add(new BackShipProjectiles(TextureLoader.backshipLazer, this.w - 25.0f, this.h / 2.0f + this.h / 8.0f + 5.0f, 50.0f, 10.0f, false, Colors.red, this.r, new Vector2f(this.LockPosition.x, this.LockPosition.y)));
                    this.LockPosition.set(EntityPlayer.xl + EntityPlayer.wc / 2.0f - (this.w - 25.0f), EntityPlayer.yl + EntityPlayer.hc / 2.0f - (Display.getHeight() - this.h / 8.0f - 5.0f)).normalize();
                    this.r = -(float)Math.toDegrees(Math.atan2(this.LockPosition.x, this.LockPosition.y)) + 90.0f;
                    ProjectilesManager.BSprojectiles.add(new BackShipProjectiles(TextureLoader.backshipLazer, this.w - 25.0f, Display.getHeight() - this.h / 8.0f - 5.0f, 50.0f, 10.0f, false, Colors.red, this.r, new Vector2f(this.LockPosition.x, this.LockPosition.y)));
                }
            }
            if (this.shootTime > 450000L) {
                BackShip.shoot = false;
                this.shootTime = 200000L;
                this.p = 0;
                this.xo = 0;
                this.yo = 0;
                BackShip.lock = false;
                BackShip.aim = false;
                EntityPlayer.alpha = 0.0f;
            }
            if (EntityPlayer.xc > 50000.0f && this.xa < this.w) {
                ++this.xa;
            }
        }
        else {
            if (EntityPlayer.xc > 101000.0f && this.getTime() - this.shootTime > 1000L) {
                this.shootTime += 1000L;
            }
            if (!EntityPlayer.dead) {
                if (this.shootTime > 800000L && this.shootTime < 900000L) {
                    BackShip.aim = true;
                }
                if (this.shootTime > 1100000L && this.shootTime < 1105000L) {
                    BackShip.aim = false;
                    BackShip.lock = true;
                }
                if (this.shootTime > 800000L && this.shootTime < 820000L) {
                    this.xo = 1;
                }
                if (this.shootTime > 820000L && this.shootTime < 840000L) {
                    this.xo = 2;
                }
                if (this.shootTime > 840000L && this.shootTime < 860000L) {
                    this.xo = 3;
                }
                if (this.shootTime > 860000L && this.shootTime < 880000L) {
                    this.xo = 4;
                }
                if (this.shootTime > 880000L && this.shootTime < 900000L) {
                    this.xo = 5;
                }
                if (this.shootTime > 900000L && this.shootTime < 920000L) {
                    this.xo = 6;
                }
                if (this.shootTime > 920000L && this.shootTime < 940000L) {
                    this.xo = 7;
                }
                if (this.shootTime > 940000L && this.shootTime < 960000L) {
                    this.xo = 0;
                    this.yo = 1;
                }
                if (this.shootTime > 960000L && this.shootTime < 980000L) {
                    this.xo = 1;
                }
                if (this.shootTime > 980000L && this.shootTime < 1000000L) {
                    this.xo = 2;
                }
                if (this.shootTime > 1000000L && this.shootTime < 1020000L) {
                    this.xo = 3;
                }
                if (this.shootTime > 1020000L && this.shootTime < 1040000L) {
                    this.xo = 4;
                }
                if (this.shootTime > 1040000L && this.shootTime < 1060000L) {
                    this.xo = 5;
                }
                if (this.shootTime > 1200000L && this.shootTime < 1250000L) {
                    EntityPlayer.alpha -= 0.1f;
                }
                if (this.shootTime > 1230000 + this.p && this.shootTime < 1250000 + this.p) {
                    if (!SoundButton.mute && !BackShip.shoot) {
                        BackShip.shoot = true;
                        this.sound.play(PlaySound.backShip);
                    }
                    this.LockPosition.set(EntityPlayer.xl + EntityPlayer.wc / 2.0f - (this.w - 25.0f), EntityPlayer.yl + EntityPlayer.hc / 2.0f - this.h / 8.0f).normalize();
                    this.r = -(float)Math.toDegrees(Math.atan2(this.LockPosition.x, this.LockPosition.y)) + 90.0f;
                    ProjectilesManager.BSprojectiles.add(new BackShipProjectiles(TextureLoader.backshipLazer, this.w - 25.0f, this.h / 8.0f, 50.0f, 10.0f, false, Colors.red, this.r, new Vector2f(this.LockPosition.x, this.LockPosition.y)));
                    this.LockPosition.set(EntityPlayer.xl + EntityPlayer.wc / 2.0f - (this.w - 25.0f), EntityPlayer.yl + EntityPlayer.hc / 2.0f - (this.h / 2.0f - this.h / 8.0f) - 5.0f).normalize();
                    this.r = -(float)Math.toDegrees(Math.atan2(this.LockPosition.x, this.LockPosition.y)) + 90.0f;
                    ProjectilesManager.BSprojectiles.add(new BackShipProjectiles(TextureLoader.backshipLazer, this.w - 25.0f, this.h / 2.0f - this.h / 8.0f - 5.0f, 50.0f, 10.0f, false, Colors.red, this.r, new Vector2f(this.LockPosition.x, this.LockPosition.y)));
                    this.LockPosition.set(EntityPlayer.xl + EntityPlayer.wc / 2.0f - (this.w - 25.0f), EntityPlayer.yl + EntityPlayer.hc / 2.0f - (this.h / 2.0f + this.h / 8.0f) + 5.0f).normalize();
                    this.r = -(float)Math.toDegrees(Math.atan2(this.LockPosition.x, this.LockPosition.y)) + 90.0f;
                    ProjectilesManager.BSprojectiles.add(new BackShipProjectiles(TextureLoader.backshipLazer, this.w - 25.0f, this.h / 2.0f + this.h / 8.0f + 5.0f, 50.0f, 10.0f, false, Colors.red, this.r, new Vector2f(this.LockPosition.x, this.LockPosition.y)));
                    this.LockPosition.set(EntityPlayer.xl + EntityPlayer.wc / 2.0f - (this.w - 25.0f), EntityPlayer.yl + EntityPlayer.hc / 2.0f - (Display.getHeight() - this.h / 8.0f - 5.0f)).normalize();
                    this.r = -(float)Math.toDegrees(Math.atan2(this.LockPosition.x, this.LockPosition.y)) + 90.0f;
                    ProjectilesManager.BSprojectiles.add(new BackShipProjectiles(TextureLoader.backshipLazer, this.w - 25.0f, Display.getHeight() - this.h / 8.0f - 5.0f, 50.0f, 10.0f, false, Colors.red, this.r, new Vector2f(this.LockPosition.x, this.LockPosition.y)));
                }
                if (1270000 + this.p < 1500000 && this.shootTime > 1270000 + this.p) {
                    this.p += 40000;
                    BackShip.shoot = false;
                }
            }
            if (this.shootTime > 1500000L) {
                this.shootTime = 0L;
                this.p = 0;
                this.xo = 0;
                this.yo = 0;
                BackShip.lock = false;
                BackShip.aim = false;
                EntityPlayer.alpha = 0.0f;
            }
            if (EntityPlayer.xc > 100000.0f && this.xa < this.w) {
                ++this.xa;
            }
        }
        this.x = -Camera.scrollX - this.w + this.xa;
        this.y = 0.0f;
    }
    
    public void render() {
        this.texture.bind();
        GL11.glTexParameteri(3553, 10241, 9728);
        GL11.glTexParameteri(3553, 10240, 9728);
        Quads.QuadM(this.x, this.y, this.w, this.h, Colors.white, 16.0f, this.xo, this.yo, 0.0f);
        if (EntityManager.Extra && EntityPlayer.xc > 50000.0f) {
            TextureLoader.backshipLazer.bind();
            GL11.glTexParameteri(3553, 10241, 9728);
            GL11.glTexParameteri(3553, 10240, 9728);
            Quads.QuadS(-Camera.scrollX, 0.0f, (float)Display.getWidth(), (float)(Display.getHeight() / 20), Colors.white, 0.0f);
            Quads.QuadS(-Camera.scrollX, (float)(Display.getHeight() - Display.getHeight() / 20), (float)Display.getWidth(), (float)(Display.getHeight() / 20), Colors.white, 0.0f);
        }
    }
    
    @Override
    protected void light() {
    }
}
