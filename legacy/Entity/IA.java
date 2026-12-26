package Entity;

import org.newdawn.slick.opengl.*;
import Game.*;
import Math.*;
import Projectiles.*;
import Effects.*;
import java.util.*;
import java.io.*;
import org.lwjgl.opengl.*;
import Graphics.*;

public class IA extends Entity
{
    PlaySound sound;
    public static float distanceMin;
    private boolean shoot;
    public static boolean dead;
    public static int score;
    public static int highScore;
    public static int up;
    public static int shield;
    public static int xl;
    public static int yl;
    private long shootTime;
    private int xa;
    private int time;
    private int xMove;
    private int yMove;
    public static float xc;
    public static float yc;
    public static float wc;
    public static float hc;
    public static float xac;
    public static boolean save;
    public static float alpha;
    
    static {
        IA.distanceMin = -1.0f;
    }
    
    public IA(final Texture texture, final float x, final float y, final float w, final float h, final float[] color, final boolean remove, final float rotation) {
        super(texture, x, y, w, h, color, remove, rotation);
        this.sound = new PlaySound();
        this.xa = (int)(Display.getWidth() / 2 - this.w / 2.0f);
        this.time = 0;
    }
    
    public long getTime() {
        return System.nanoTime() / 1000000L;
    }
    
    @Override
    protected void update() {
        if (IA.highScore < IA.score) {
            IA.highScore = IA.score;
        }
        if (!IA.dead) {
            this.x = (float)((int)(-Camera.scrollX) + this.xa);
            if (!this.shoot) {
                this.shootTime = 0L;
                this.shoot = true;
                if (!SoundButton.mute) {
                    this.sound.play(PlaySound.shoot);
                }
                if (IA.up == 7) {
                    int p = 40;
                    for (int i = 0; i < 18; ++i) {
                        final float xd = (float)Math.cos(Math.toRadians(p));
                        final float yd = (float)Math.sin(Math.toRadians(p));
                        ProjectilesManager.projectilesIA.add(new LazerIA(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + this.h / 2.0f - 5.0f, 50.0f, 10.0f, false, Colors.pink, (float)p, new Vector2f(xd, yd)));
                        p -= 5;
                    }
                }
                else if (IA.up == 6) {
                    ProjectilesManager.projectilesIA.add(new LazerIA(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + this.h / 2.0f - 5.0f, 50.0f, 10.0f, false, Colors.gold, 0.0f, new Vector2f(1.0f, 0.0f)));
                    ProjectilesManager.projectilesIA.add(new LazerIA(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + 5.0f, 50.0f, 10.0f, false, Colors.gold, 0.0f, new Vector2f(1.0f, 0.0f)));
                    ProjectilesManager.projectilesIA.add(new LazerIA(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + this.h - 15.0f, 50.0f, 10.0f, false, Colors.gold, 0.0f, new Vector2f(1.0f, 0.0f)));
                    float xd2 = (float)Math.cos(Math.toRadians(10.0));
                    float yd2 = (float)Math.sin(Math.toRadians(10.0));
                    ProjectilesManager.projectilesIA.add(new LazerIA(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + this.h / 2.0f - 5.0f, 50.0f, 10.0f, false, Colors.gold, 10.0f, new Vector2f(xd2, yd2)));
                    xd2 = (float)Math.cos(Math.toRadians(-10.0));
                    yd2 = (float)Math.sin(Math.toRadians(-10.0));
                    ProjectilesManager.projectilesIA.add(new LazerIA(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + this.h / 2.0f - 5.0f, 50.0f, 10.0f, false, Colors.gold, -10.0f, new Vector2f(xd2, yd2)));
                    xd2 = (float)Math.cos(Math.toRadians(15.0));
                    yd2 = (float)Math.sin(Math.toRadians(15.0));
                    ProjectilesManager.projectilesIA.add(new LazerIA(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + this.h / 2.0f - 5.0f, 50.0f, 10.0f, false, Colors.gold, 15.0f, new Vector2f(xd2, yd2)));
                    xd2 = (float)Math.cos(Math.toRadians(-15.0));
                    yd2 = (float)Math.sin(Math.toRadians(-15.0));
                    ProjectilesManager.projectilesIA.add(new LazerIA(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + this.h / 2.0f - 5.0f, 50.0f, 10.0f, false, Colors.gold, -15.0f, new Vector2f(xd2, yd2)));
                    xd2 = (float)Math.cos(Math.toRadians(5.0));
                    yd2 = (float)Math.sin(Math.toRadians(5.0));
                    ProjectilesManager.projectilesIA.add(new LazerIA(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + this.h / 2.0f - 5.0f, 50.0f, 10.0f, false, Colors.gold, 5.0f, new Vector2f(xd2, yd2)));
                    xd2 = (float)Math.cos(Math.toRadians(-5.0));
                    yd2 = (float)Math.sin(Math.toRadians(-5.0));
                    ProjectilesManager.projectilesIA.add(new LazerIA(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + this.h / 2.0f - 5.0f, 50.0f, 10.0f, false, Colors.gold, -5.0f, new Vector2f(xd2, yd2)));
                }
                else {
                    if (IA.up <= 0) {
                        ProjectilesManager.projectilesIA.add(new LazerIA(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + this.h / 2.0f - 5.0f, 50.0f, 10.0f, false, Colors.green, 0.0f, new Vector2f(1.0f, 0.0f)));
                    }
                    if (IA.up >= 1) {
                        ProjectilesManager.projectilesIA.add(new LazerIA(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + 5.0f, 50.0f, 10.0f, false, Colors.green, 0.0f, new Vector2f(1.0f, 0.0f)));
                        ProjectilesManager.projectilesIA.add(new LazerIA(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + this.h - 15.0f, 50.0f, 10.0f, false, Colors.green, 0.0f, new Vector2f(1.0f, 0.0f)));
                    }
                    if (IA.up >= 2) {
                        ProjectilesManager.projectilesIA.add(new LazerIA(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + this.h / 2.0f - 5.0f, 50.0f, 10.0f, false, Colors.green, 0.0f, new Vector2f(1.0f, 0.0f)));
                    }
                    if (IA.up >= 3) {
                        float xd2 = (float)Math.cos(Math.toRadians(10.0));
                        float yd2 = (float)Math.sin(Math.toRadians(10.0));
                        ProjectilesManager.projectilesIA.add(new LazerIA(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + this.h / 2.0f - 5.0f, 50.0f, 10.0f, false, Colors.green, 10.0f, new Vector2f(xd2, yd2)));
                        xd2 = (float)Math.cos(Math.toRadians(-10.0));
                        yd2 = (float)Math.sin(Math.toRadians(-10.0));
                        ProjectilesManager.projectilesIA.add(new LazerIA(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + this.h / 2.0f - 5.0f, 50.0f, 10.0f, false, Colors.green, -10.0f, new Vector2f(xd2, yd2)));
                    }
                    if (IA.up >= 4) {
                        float xd2 = (float)Math.cos(Math.toRadians(15.0));
                        float yd2 = (float)Math.sin(Math.toRadians(15.0));
                        ProjectilesManager.projectilesIA.add(new LazerIA(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + this.h / 2.0f - 5.0f, 50.0f, 10.0f, false, Colors.green, 15.0f, new Vector2f(xd2, yd2)));
                        xd2 = (float)Math.cos(Math.toRadians(-15.0));
                        yd2 = (float)Math.sin(Math.toRadians(-15.0));
                        ProjectilesManager.projectilesIA.add(new LazerIA(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + this.h / 2.0f - 5.0f, 50.0f, 10.0f, false, Colors.green, -15.0f, new Vector2f(xd2, yd2)));
                    }
                    if (IA.up == 5) {
                        float xd2 = (float)Math.cos(Math.toRadians(5.0));
                        float yd2 = (float)Math.sin(Math.toRadians(5.0));
                        ProjectilesManager.projectilesIA.add(new LazerIA(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + this.h / 2.0f - 5.0f, 50.0f, 10.0f, false, Colors.green, 5.0f, new Vector2f(xd2, yd2)));
                        xd2 = (float)Math.cos(Math.toRadians(-5.0));
                        yd2 = (float)Math.sin(Math.toRadians(-5.0));
                        ProjectilesManager.projectilesIA.add(new LazerIA(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + this.h / 2.0f - 5.0f, 50.0f, 10.0f, false, Colors.green, -5.0f, new Vector2f(xd2, yd2)));
                    }
                }
            }
            if (this.getTime() - this.shootTime > 1000L) {
                this.shootTime += 1000L;
            }
            if (this.shootTime > 8000 + 1000 * IA.up) {
                this.shoot = false;
                this.shootTime = 0L;
            }
            int index = 0;
            int p2 = 0;
            float distance = 0.0f;
            for (final Entity item : EntityManager.Items) {
                distance = item.x - (-Camera.scrollX + this.xa + this.w);
                if (IA.distanceMin == -1.0f) {
                    IA.distanceMin = distance;
                }
                if (distance < IA.distanceMin) {
                    IA.distanceMin = distance;
                    p2 = index;
                }
                ++index;
            }
            if (EntityManager.Items.get(p2).x - (-Camera.scrollX + this.xa + this.w) < 1000.0f) {
                if (EntityManager.Items.get(p2).y + EntityManager.Items.get(p2).h / 2.0f - 10.0f > this.y + this.h / 2.0f) {
                    this.yMove = 10;
                }
                else if (EntityManager.Items.get(p2).y + EntityManager.Items.get(p2).h / 2.0f + 10.0f < this.y + this.h / 2.0f) {
                    this.yMove = -10;
                }
            }
            if (BackShip.aim) {
                this.xMove = 5;
                if (this.y + this.h / 2.0f < Display.getHeight() / 2) {
                    this.yMove = -10;
                }
                else {
                    this.yMove = 10;
                }
            }
            if (this.xa + this.w > Display.getWidth() / 3 * 4) {
                this.xMove = -10;
            }
            if (BackShip.lock) {
                if (EntityPlayer.yl < Display.getHeight() / 4 * 3) {
                    this.yMove = 10;
                }
                else {
                    this.yMove = -10;
                }
            }
            if (this.y < Display.getHeight() / 8) {
                this.yMove = 10;
            }
            if (this.y + this.h > Display.getHeight() - Display.getHeight() / 8) {
                this.yMove = -10;
            }
            for (final Entity asteroid : EntityManager.asteroids) {
                if (-Camera.scrollX + this.xa + this.w - asteroid.x > -100.0f && this.y > asteroid.y && this.y < asteroid.y + asteroid.h) {
                    this.xMove = -10;
                    this.yMove = 5;
                }
                else {
                    if (-Camera.scrollX + this.xa + this.w - asteroid.x <= -100.0f || this.y + this.h >= asteroid.y + asteroid.h || this.y + this.h <= asteroid.y) {
                        continue;
                    }
                    this.xMove = -10;
                    this.yMove = -5;
                }
            }
            for (final Projectile projectiles : ProjectilesManager.Eprojectiles) {
                if (-Camera.scrollX + this.xa + this.w - projectiles.x > -100.0f && this.y > projectiles.y && this.y < projectiles.y + projectiles.h) {
                    this.xMove = -10;
                    this.yMove = 5;
                }
                else if (-Camera.scrollX + this.xa + this.w - projectiles.x > -100.0f && this.y + this.h < projectiles.y + projectiles.h && this.y + this.h > projectiles.y) {
                    this.xMove = -10;
                    this.yMove = -5;
                }
                else if (-Camera.scrollX + this.xa + this.w - projectiles.x > -100.0f && projectiles.y > this.y && projectiles.y + projectiles.h < this.y + this.h && projectiles.y + projectiles.h / 2.0f <= this.y + this.h / 2.0f) {
                    this.xMove = -10;
                    this.yMove = 5;
                }
                else {
                    if (-Camera.scrollX + this.xa + this.w - projectiles.x <= -100.0f || projectiles.y <= this.y || projectiles.y + projectiles.h >= this.y + this.h || projectiles.y + projectiles.h / 2.0f <= this.y + this.h / 2.0f) {
                        continue;
                    }
                    this.xMove = -10;
                    this.yMove = -5;
                }
            }
            for (final Projectile projectiles : ProjectilesManager.BSprojectiles) {
                if (this.y > projectiles.y && this.y < projectiles.y + projectiles.h) {
                    this.yMove = 10;
                }
                else {
                    if (this.y + this.h >= projectiles.y + projectiles.h || this.y + this.h <= projectiles.y) {
                        continue;
                    }
                    this.yMove = -10;
                }
            }
            if (this.xa < Display.getHeight() / 3 - Display.getWidth() / 16) {
                this.xMove = 10;
            }
            this.y += this.yMove;
            this.xa += this.xMove;
            if (this.y < 0.0f) {
                this.y = 0.0f;
            }
            if (this.y + this.h > Display.getHeight()) {
                this.y = Display.getHeight() - this.h;
            }
            if (this.xa + this.w > Display.getWidth()) {
                this.xa = (int)(Display.getWidth() - this.w);
            }
            if (this.x < 102000.0f) {
                if (this.xa < 1) {
                    this.xa = 0;
                }
            }
            else if (this.x < -Camera.scrollX + Display.getWidth() / 20) {
                IA.dead = true;
                EntityPlayer.dead = true;
            }
            IA.xc = this.x;
            IA.yc = this.y;
            IA.wc = this.w;
            IA.hc = this.h;
            IA.xac = (float)this.xa;
        }
        if (IA.dead && !IA.save) {
            this.save();
            IA.save = true;
        }
        if (!IA.dead) {
            ++this.time;
            if (this.time > 5) {
                this.time = 0;
                ParticlesManager.particles.add(new JParticles(TextureLoader.particle, this.x + this.w / 2.0f, this.y + this.h / 2.0f - Display.getHeight() / 45 / 2, (float)(Display.getHeight() / 45), (float)(Display.getHeight() / 45), false, Colors.green, 1.0f));
            }
        }
    }
    
    private void save() {
        try {
            final PrintWriter writer = new PrintWriter("HighScoreIA", "UTF-8");
            writer.println(IA.highScore);
            writer.close();
        }
        catch (FileNotFoundException ex) {}
        catch (UnsupportedEncodingException ex2) {}
    }
    
    @Override
    protected void render() {
        this.texture.bind();
        GL11.glTexParameteri(3553, 10241, 9728);
        GL11.glTexParameteri(3553, 10240, 9728);
        Quads.QuadS(-Camera.scrollX + this.xa, this.y, this.w, this.h, this.color, this.rotation);
        TextureLoader.shield.bind();
        if (IA.shield == 1) {
            GL11.glTexParameteri(3553, 10241, 9728);
            GL11.glTexParameteri(3553, 10240, 9728);
            Quads.QuadS(-Camera.scrollX + this.xa - this.w + this.w / 2.0f, this.y - this.h + this.h / 2.0f, this.w * 2.0f, this.h * 2.0f, Colors.green25, this.rotation);
        }
        if (IA.shield == 2) {
            GL11.glTexParameteri(3553, 10241, 9728);
            GL11.glTexParameteri(3553, 10240, 9728);
            Quads.QuadS(-Camera.scrollX + this.xa - this.w + this.w / 2.0f, this.y - this.h + this.h / 2.0f, this.w * 2.0f, this.h * 2.0f, Colors.green50, this.rotation);
        }
        if (IA.shield == 3) {
            GL11.glTexParameteri(3553, 10241, 9728);
            GL11.glTexParameteri(3553, 10240, 9728);
            Quads.QuadS(-Camera.scrollX + this.xa - this.w + this.w / 2.0f, this.y - this.h + this.h / 2.0f, this.w * 2.0f, this.h * 2.0f, Colors.green, this.rotation);
        }
        if (IA.shield == 4) {
            GL11.glTexParameteri(3553, 10241, 9728);
            GL11.glTexParameteri(3553, 10240, 9728);
            Quads.QuadS(-Camera.scrollX + this.xa - this.w + this.w / 2.0f, this.y - this.h + this.h / 2.0f, this.w * 2.0f, this.h * 2.0f, Colors.gold50, this.rotation);
        }
        if (IA.shield == 5) {
            GL11.glTexParameteri(3553, 10241, 9728);
            GL11.glTexParameteri(3553, 10240, 9728);
            Quads.QuadS(-Camera.scrollX + this.xa - this.w + this.w / 2.0f, this.y - this.h + this.h / 2.0f, this.w * 2.0f, this.h * 2.0f, Colors.gold, this.rotation);
        }
        if (IA.shield == 6) {
            GL11.glTexParameteri(3553, 10241, 9728);
            GL11.glTexParameteri(3553, 10240, 9728);
            Quads.QuadS(-Camera.scrollX + this.xa - this.w + this.w / 2.0f, this.y - this.h + this.h / 2.0f, this.w * 2.0f, this.h * 2.0f, Colors.pink50, this.rotation);
        }
        if (IA.shield == 7) {
            GL11.glTexParameteri(3553, 10241, 9728);
            GL11.glTexParameteri(3553, 10240, 9728);
            Quads.QuadS(-Camera.scrollX + this.xa - this.w + this.w / 2.0f, this.y - this.h + this.h / 2.0f, this.w * 2.0f, this.h * 2.0f, Colors.pink, this.rotation);
        }
    }
    
    @Override
    protected void light() {
        if (IA.shield >= 4 && IA.shield <= 5) {
            if (LightButton.light == 1) {
                GL11.glBlendFunc(770, 1);
                TextureLoader.light.bind();
                GL11.glTexParameteri(3553, 10241, 9728);
                GL11.glTexParameteri(3553, 10240, 9728);
                Quads.QuadS(this.x + this.w / 2.0f - 99.0f, this.y + this.h / 2.0f - 99.0f, 100.0f, 100.0f, Colors.gold, 0.0f);
                Quads.QuadS(this.x + this.w / 2.0f - 1.0f, this.y + this.h / 2.0f - 99.0f, 100.0f, 100.0f, Colors.gold, 90.0f);
                Quads.QuadS(this.x + this.w / 2.0f - 1.0f, this.y + this.h / 2.0f - 1.0f, 100.0f, 100.0f, Colors.gold, 180.0f);
                Quads.QuadS(this.x + this.w / 2.0f - 99.0f, this.y + this.h / 2.0f - 1.0f, 100.0f, 100.0f, Colors.gold, 270.0f);
                GL11.glBlendFunc(770, 771);
            }
            else if (LightButton.light == 2) {
                GL11.glBlendFunc(770, 1);
                TextureLoader.light2.bind();
                float sizes = 800.0f;
                for (int i = 0; i < 10; ++i) {
                    Quads.QuadS(this.x + this.w / 2.0f - sizes / 2.0f, this.y + this.h / 2.0f - sizes / 2.0f, sizes, sizes, new float[] { 1.0f, 1.0f, 0.0f, 0.1f }, 0.0f);
                    sizes /= 1.4f;
                }
            }
            else if (LightButton.light == 3) {
                LightManager.render(this.x + this.w / 2.0f, this.y + this.h / 2.0f, 1.0f, 1.0f, 0.0f);
            }
        }
        else if (IA.shield > 5) {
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
                float sizes = 800.0f;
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
}
