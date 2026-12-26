package Entity;

import org.newdawn.slick.opengl.*;
import org.lwjgl.input.*;
import Game.*;
import org.newdawn.slick.*;
import Effects.*;
import java.io.*;
import Math.*;
import Projectiles.*;
import org.lwjgl.opengl.*;
import Graphics.*;

public class EntityPlayer extends Entity
{
    PlaySong song;
    PlaySound sound;
    private boolean shoot;
    private boolean playsong;
    public static boolean dead;
    public static int score;
    public static int highScore;
    public static int extraHighScore;
    public static int up;
    public static int shield;
    public static int xl;
    public static int yl;
    private long shootTime;
    private int xa;
    private int time;
    private int speed;
    private int warn;
    private int r;
    public static float xc;
    public static float yc;
    public static float wc;
    public static float hc;
    public static float xac;
    public static boolean save;
    private float a;
    public static float alpha;
    
    public EntityPlayer(final Texture texture, final float x, final float y, final float w, final float h, final float[] color, final boolean remove, final float rotation) {
        super(texture, x, y, w, h, color, remove, rotation);
        this.song = new PlaySong();
        this.sound = new PlaySound();
        this.xa = (int)(Display.getWidth() / 2 - this.w / 2.0f);
        this.time = 0;
        this.speed = 10;
    }
    
    public long getTime() {
        return System.nanoTime() / 1000000L;
    }
    
    @Override
    protected void update() {
        if (EntityManager.Extra) {
            if (EntityPlayer.extraHighScore < EntityPlayer.score) {
                EntityPlayer.extraHighScore = EntityPlayer.score;
            }
        }
        else if (EntityPlayer.highScore < EntityPlayer.score) {
            EntityPlayer.highScore = EntityPlayer.score;
        }
        if (!EntityPlayer.dead) {
            this.x = (float)((int)(-Camera.scrollX) + this.xa);
            if (Keyboard.isKeyDown(42)) {
                this.speed = 5;
            }
            else {
                this.speed = 10;
            }
            if (Keyboard.isKeyDown(44) || Keyboard.isKeyDown(17)) {
                this.y -= this.speed;
            }
            if (Keyboard.isKeyDown(31)) {
                this.y += this.speed;
            }
            if (Keyboard.isKeyDown(16) || Keyboard.isKeyDown(30)) {
                this.xa -= this.speed;
            }
            if (Keyboard.isKeyDown(32)) {
                this.xa += this.speed;
            }
            try {
                if (Controllers.getController(MenuKeyboard.index).getXAxisValue() > 0.1f || Controllers.getController(MenuKeyboard.index).getXAxisValue() < -0.1f) {
                    this.xa += (int)(Controllers.getController(MenuKeyboard.index).getXAxisValue() * 10.0f);
                }
                if (Controllers.getController(MenuKeyboard.index).getYAxisValue() > 0.1f || Controllers.getController(MenuKeyboard.index).getYAxisValue() < -0.1f) {
                    this.y += Controllers.getController(MenuKeyboard.index).getYAxisValue() * 10.0f;
                }
            }
            catch (Exception ex) {}
            if (this.y < 0.0f) {
                this.y = 0.0f;
            }
            if (this.y + this.h > Display.getHeight()) {
                this.y = Display.getHeight() - this.h;
            }
            if (this.xa + this.w > Display.getWidth()) {
                this.xa = (int)(Display.getWidth() - this.w);
            }
            if (EntityManager.Extra) {
                if (this.x < 51000.0f) {
                    if (this.xa < 1) {
                        this.xa = 0;
                    }
                }
                else if (this.x < -Camera.scrollX + Display.getWidth() / 20) {
                    EntityPlayer.dead = true;
                    IA.dead = true;
                }
                if (this.x > 51000.0f) {
                    if (this.y < Display.getHeight() / 20) {
                        EntityPlayer.dead = true;
                    }
                    if (this.y + this.h > Display.getHeight() - Display.getHeight() / 20) {
                        EntityPlayer.dead = true;
                    }
                }
            }
            else if (this.x < 102000.0f) {
                if (this.xa < 1) {
                    this.xa = 0;
                }
            }
            else if (this.x < -Camera.scrollX + Display.getWidth() / 20) {
                EntityPlayer.dead = true;
                IA.dead = true;
            }
            if (Keyboard.isKeyDown(54) && !this.shoot) {
                this.shootTime = 0L;
                this.shoot = true;
                if (!SoundButton.mute) {
                    this.sound.play(PlaySound.shoot);
                }
                this.shoot();
            }
            try {
                if (Controllers.getController(MenuKeyboard.index).isButtonPressed(0) && !this.shoot) {
                    this.shootTime = 0L;
                    this.shoot = true;
                    if (!SoundButton.mute) {
                        this.sound.play(PlaySound.shoot);
                    }
                    this.shoot();
                }
            }
            catch (Exception ex2) {}
            if (this.getTime() - this.shootTime > 1000L) {
                this.shootTime += 1000L;
            }
            if (this.shootTime > 8000 + 1000 * EntityPlayer.up) {
                this.shoot = false;
                this.shootTime = 0L;
            }
            EntityPlayer.xc = this.x;
            EntityPlayer.yc = this.y;
            EntityPlayer.wc = this.w;
            EntityPlayer.hc = this.h;
            EntityPlayer.xac = (float)this.xa;
        }
        if (EntityPlayer.dead && !EntityPlayer.save) {
            this.save();
            EntityPlayer.save = true;
        }
        if (EntityPlayer.dead) {
            if (!this.playsong) {
                if (!SongButton.mute) {
                    PlaySong.extra.stop();
                    PlaySong.game.stop();
                }
                if (!SoundButton.mute) {
                    this.sound.play(PlaySound.death);
                }
                this.playsong = true;
                EntityPlayer.save = false;
            }
            if (LangButton.lang.equals("FR")) {
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 2 - Loader.text.getWidth("Game Over") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 - Loader.text.getHeight()), "Game Over", Color.cyan);
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 2 - Loader.text.getWidth("Appuyer sur R (B avec une manette) pour Relancer") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 + Loader.text.getHeight()), "Appuyer sur R (B avec une manette) pour Relancer", Color.cyan);
            }
            else {
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 2 - Loader.text.getWidth("Game Over") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 - Loader.text.getHeight()), "Game Over", Color.cyan);
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 2 - Loader.text.getWidth("Press R (B on controller) to restart") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 + Loader.text.getHeight()), "Press R (B on controller) to restart", Color.cyan);
            }
            if (Keyboard.isKeyDown(19)) {
                if (EntityPlayer.highScore < EntityPlayer.score) {
                    EntityPlayer.highScore = EntityPlayer.score;
                }
                if (EntityManager.IAon) {
                    EntityManager.StartIAGame();
                }
                else if (EntityManager.Extra) {
                    EntityManager.StartExtraGame();
                }
                else {
                    EntityManager.StartGame();
                }
            }
            try {
                if (Controllers.getController(MenuKeyboard.index).isButtonPressed(1)) {
                    if (EntityPlayer.highScore < EntityPlayer.score) {
                        EntityPlayer.highScore = EntityPlayer.score;
                    }
                    if (EntityManager.IAon) {
                        EntityManager.StartIAGame();
                    }
                    else if (EntityManager.Extra) {
                        EntityManager.StartExtraGame();
                    }
                    else {
                        EntityManager.StartGame();
                    }
                }
            }
            catch (Exception ex3) {}
        }
        if (!EntityPlayer.dead) {
            ++this.time;
            if (this.time > 5) {
                this.time = 0;
                ParticlesManager.particles.add(new JParticles(TextureLoader.particle, this.x + this.w / 2.0f, this.y + this.h / 2.0f - Display.getHeight() / 45 / 2, (float)(Display.getHeight() / 45), (float)(Display.getHeight() / 45), false, Colors.blue, 1.0f));
            }
        }
        ++this.r;
        if (EntityManager.Extra) {
            if (this.x > 22500.0f && this.x < 25000.0f) {
                if (!EntityManager.pause) {
                    this.warn -= 10;
                }
                if (this.x > 24000.0f) {
                    this.a -= 0.1f;
                }
                else if (this.a < 1.0f) {
                    this.a += 0.1f;
                }
            }
            if (this.x > 25000.0f && this.x < 25500.0f) {
                this.warn = 0;
                this.a = 0.0f;
            }
            if (this.x > 50000.0f && this.x < 52500.0f) {
                if (!EntityManager.pause) {
                    this.warn -= 10;
                }
                if (this.x > 51500.0f) {
                    this.a -= 0.05f;
                }
                else if (this.a < 1.0f) {
                    this.a += 0.05f;
                }
            }
        }
        else {
            if (this.x > 45000.0f && this.x < 50000.0f) {
                if (!EntityManager.pause) {
                    this.warn -= 5;
                }
                if (this.x > 48000.0f) {
                    this.a -= 0.05f;
                }
                else if (this.a < 1.0f) {
                    this.a += 0.05f;
                }
            }
            if (this.x > 50000.0f && this.x < 51000.0f) {
                this.warn = 0;
                this.a = 0.0f;
            }
            if (this.x > 100000.0f && this.x < 105000.0f) {
                if (!EntityManager.pause) {
                    this.warn -= 5;
                }
                if (this.x > 103000.0f) {
                    this.a -= 0.05f;
                }
                else if (this.a < 1.0f) {
                    this.a += 0.05f;
                }
            }
        }
    }
    
    private void save() {
        if (EntityPlayer.score >= 10000) {
            ExtraPlayButton.unlocked = true;
        }
        try {
            final PrintWriter writer = new PrintWriter("HighScore", "UTF-8");
            writer.println(EntityPlayer.highScore);
            writer.println(ExtraPlayButton.unlocked);
            writer.println(EntityPlayer.extraHighScore);
            writer.println(SoundButton.mute);
            writer.println(SongButton.mute);
            writer.println(LangButton.lang);
            writer.println(LightButton.light);
            writer.close();
        }
        catch (FileNotFoundException ex) {}
        catch (UnsupportedEncodingException ex2) {}
    }
    
    protected void shoot() {
        if (EntityPlayer.up == 7) {
            int p = 40;
            for (int i = 0; i < 18; ++i) {
                final float xd = (float)Math.cos(Math.toRadians(p));
                final float yd = (float)Math.sin(Math.toRadians(p));
                ProjectilesManager.projectiles.add(new Lazer(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + this.h / 2.0f - 5.0f, 50.0f, 10.0f, false, Colors.pink, (float)p, new Vector2f(xd, yd)));
                p -= 5;
            }
        }
        else if (EntityPlayer.up == 6) {
            ProjectilesManager.projectiles.add(new Lazer(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + this.h / 2.0f - 5.0f, 50.0f, 10.0f, false, Colors.gold, 0.0f, new Vector2f(1.0f, 0.0f)));
            ProjectilesManager.projectiles.add(new Lazer(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + 5.0f, 50.0f, 10.0f, false, Colors.gold, 0.0f, new Vector2f(1.0f, 0.0f)));
            ProjectilesManager.projectiles.add(new Lazer(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + this.h - 15.0f, 50.0f, 10.0f, false, Colors.gold, 0.0f, new Vector2f(1.0f, 0.0f)));
            float xd2 = (float)Math.cos(Math.toRadians(10.0));
            float yd2 = (float)Math.sin(Math.toRadians(10.0));
            ProjectilesManager.projectiles.add(new Lazer(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + this.h / 2.0f - 5.0f, 50.0f, 10.0f, false, Colors.gold, 10.0f, new Vector2f(xd2, yd2)));
            xd2 = (float)Math.cos(Math.toRadians(-10.0));
            yd2 = (float)Math.sin(Math.toRadians(-10.0));
            ProjectilesManager.projectiles.add(new Lazer(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + this.h / 2.0f - 5.0f, 50.0f, 10.0f, false, Colors.gold, -10.0f, new Vector2f(xd2, yd2)));
            xd2 = (float)Math.cos(Math.toRadians(15.0));
            yd2 = (float)Math.sin(Math.toRadians(15.0));
            ProjectilesManager.projectiles.add(new Lazer(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + this.h / 2.0f - 5.0f, 50.0f, 10.0f, false, Colors.gold, 15.0f, new Vector2f(xd2, yd2)));
            xd2 = (float)Math.cos(Math.toRadians(-15.0));
            yd2 = (float)Math.sin(Math.toRadians(-15.0));
            ProjectilesManager.projectiles.add(new Lazer(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + this.h / 2.0f - 5.0f, 50.0f, 10.0f, false, Colors.gold, -15.0f, new Vector2f(xd2, yd2)));
            xd2 = (float)Math.cos(Math.toRadians(5.0));
            yd2 = (float)Math.sin(Math.toRadians(5.0));
            ProjectilesManager.projectiles.add(new Lazer(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + this.h / 2.0f - 5.0f, 50.0f, 10.0f, false, Colors.gold, 5.0f, new Vector2f(xd2, yd2)));
            xd2 = (float)Math.cos(Math.toRadians(-5.0));
            yd2 = (float)Math.sin(Math.toRadians(-5.0));
            ProjectilesManager.projectiles.add(new Lazer(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + this.h / 2.0f - 5.0f, 50.0f, 10.0f, false, Colors.gold, -5.0f, new Vector2f(xd2, yd2)));
        }
        else {
            if (EntityPlayer.up <= 0) {
                ProjectilesManager.projectiles.add(new Lazer(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + this.h / 2.0f - 5.0f, 50.0f, 10.0f, false, Colors.blue, 0.0f, new Vector2f(1.0f, 0.0f)));
            }
            if (EntityPlayer.up >= 1) {
                ProjectilesManager.projectiles.add(new Lazer(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + 5.0f, 50.0f, 10.0f, false, Colors.blue, 0.0f, new Vector2f(1.0f, 0.0f)));
                ProjectilesManager.projectiles.add(new Lazer(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + this.h - 15.0f, 50.0f, 10.0f, false, Colors.blue, 0.0f, new Vector2f(1.0f, 0.0f)));
            }
            if (EntityPlayer.up >= 2) {
                ProjectilesManager.projectiles.add(new Lazer(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + this.h / 2.0f - 5.0f, 50.0f, 10.0f, false, Colors.blue, 0.0f, new Vector2f(1.0f, 0.0f)));
            }
            if (EntityPlayer.up >= 3) {
                float xd2 = (float)Math.cos(Math.toRadians(10.0));
                float yd2 = (float)Math.sin(Math.toRadians(10.0));
                ProjectilesManager.projectiles.add(new Lazer(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + this.h / 2.0f - 5.0f, 50.0f, 10.0f, false, Colors.blue, 10.0f, new Vector2f(xd2, yd2)));
                xd2 = (float)Math.cos(Math.toRadians(-10.0));
                yd2 = (float)Math.sin(Math.toRadians(-10.0));
                ProjectilesManager.projectiles.add(new Lazer(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + this.h / 2.0f - 5.0f, 50.0f, 10.0f, false, Colors.blue, -10.0f, new Vector2f(xd2, yd2)));
            }
            if (EntityPlayer.up >= 4) {
                float xd2 = (float)Math.cos(Math.toRadians(15.0));
                float yd2 = (float)Math.sin(Math.toRadians(15.0));
                ProjectilesManager.projectiles.add(new Lazer(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + this.h / 2.0f - 5.0f, 50.0f, 10.0f, false, Colors.blue, 15.0f, new Vector2f(xd2, yd2)));
                xd2 = (float)Math.cos(Math.toRadians(-15.0));
                yd2 = (float)Math.sin(Math.toRadians(-15.0));
                ProjectilesManager.projectiles.add(new Lazer(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + this.h / 2.0f - 5.0f, 50.0f, 10.0f, false, Colors.blue, -15.0f, new Vector2f(xd2, yd2)));
            }
            if (EntityPlayer.up == 5) {
                float xd2 = (float)Math.cos(Math.toRadians(5.0));
                float yd2 = (float)Math.sin(Math.toRadians(5.0));
                ProjectilesManager.projectiles.add(new Lazer(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + this.h / 2.0f - 5.0f, 50.0f, 10.0f, false, Colors.blue, 5.0f, new Vector2f(xd2, yd2)));
                xd2 = (float)Math.cos(Math.toRadians(-5.0));
                yd2 = (float)Math.sin(Math.toRadians(-5.0));
                ProjectilesManager.projectiles.add(new Lazer(TextureLoader.lazer, this.x + this.w / 2.0f, this.y + this.h / 2.0f - 5.0f, 50.0f, 10.0f, false, Colors.blue, -5.0f, new Vector2f(xd2, yd2)));
            }
        }
    }
    
    @Override
    protected void render() {
        if (EntityManager.Extra) {
            if (this.x > 22500.0f && this.x < 25000.0f) {
                TextureLoader.warning.bind();
                GL11.glTexParameteri(3553, 10241, 9728);
                GL11.glTexParameteri(3553, 10240, 9728);
                Quads.QuadS(-Camera.scrollX + 0.0f + this.warn, 0.0f, (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 1.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 + this.warn, 0.0f, (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 1.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 * 2 + this.warn, 0.0f, (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 1.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 * 3 + this.warn, 0.0f, (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 1.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 * 4 + this.warn, 0.0f, (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 1.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 * 5 + this.warn, 0.0f, (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 1.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 * 6 + this.warn, 0.0f, (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 1.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 * 7 + this.warn, 0.0f, (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 1.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + 0.0f - this.warn / 4, (float)(Display.getHeight() - Display.getHeight() / 10), (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 1.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 - this.warn / 4, (float)(Display.getHeight() - Display.getHeight() / 10), (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 1.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 * 2 - this.warn / 4, (float)(Display.getHeight() - Display.getHeight() / 10), (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 1.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 * 3 - this.warn / 4, (float)(Display.getHeight() - Display.getHeight() / 10), (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 1.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX - Display.getWidth() / 4 * 1 - this.warn / 4, (float)(Display.getHeight() - Display.getHeight() / 10), (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 1.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX - Display.getWidth() / 4 * 2 - this.warn / 4, (float)(Display.getHeight() - Display.getHeight() / 10), (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 1.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX - Display.getWidth() / 4 * 3 - this.warn / 4, (float)(Display.getHeight() - Display.getHeight() / 10), (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 1.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX - Display.getWidth() / 4 * 4 - this.warn / 4, (float)(Display.getHeight() - Display.getHeight() / 10), (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 1.0f, 0.0f, this.a }, this.rotation);
            }
            if (this.x > 50000.0f && this.x < 52500.0f) {
                TextureLoader.warning.bind();
                GL11.glTexParameteri(3553, 10241, 9728);
                GL11.glTexParameteri(3553, 10240, 9728);
                Quads.QuadS(-Camera.scrollX + 0.0f + this.warn, 0.0f, (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 0.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 + this.warn, 0.0f, (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 0.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 * 2 + this.warn, 0.0f, (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 0.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 * 3 + this.warn, 0.0f, (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 0.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 * 4 + this.warn, 0.0f, (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 0.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 * 5 + this.warn, 0.0f, (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 0.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 * 6 + this.warn, 0.0f, (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 0.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 * 7 + this.warn, 0.0f, (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 0.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + 0.0f - this.warn / 4, (float)(Display.getHeight() - Display.getHeight() / 10), (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 0.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 - this.warn / 4, (float)(Display.getHeight() - Display.getHeight() / 10), (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 0.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 * 2 - this.warn / 4, (float)(Display.getHeight() - Display.getHeight() / 10), (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 0.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 * 3 - this.warn / 4, (float)(Display.getHeight() - Display.getHeight() / 10), (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 0.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX - Display.getWidth() / 4 * 1 - this.warn / 4, (float)(Display.getHeight() - Display.getHeight() / 10), (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 0.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX - Display.getWidth() / 4 * 2 - this.warn / 4, (float)(Display.getHeight() - Display.getHeight() / 10), (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 0.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX - Display.getWidth() / 4 * 3 - this.warn / 4, (float)(Display.getHeight() - Display.getHeight() / 10), (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 0.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX - Display.getWidth() / 4 * 4 - this.warn / 4, (float)(Display.getHeight() - Display.getHeight() / 10), (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 0.0f, 0.0f, this.a }, this.rotation);
            }
        }
        else {
            if (this.x > 45000.0f && this.x < 50000.0f) {
                TextureLoader.warning.bind();
                GL11.glTexParameteri(3553, 10241, 9728);
                GL11.glTexParameteri(3553, 10240, 9728);
                Quads.QuadS(-Camera.scrollX + 0.0f + this.warn, 0.0f, (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 1.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 + this.warn, 0.0f, (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 1.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 * 2 + this.warn, 0.0f, (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 1.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 * 3 + this.warn, 0.0f, (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 1.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 * 4 + this.warn, 0.0f, (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 1.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 * 5 + this.warn, 0.0f, (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 1.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 * 6 + this.warn, 0.0f, (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 1.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 * 7 + this.warn, 0.0f, (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 1.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + 0.0f - this.warn / 4, (float)(Display.getHeight() - Display.getHeight() / 10), (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 1.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 - this.warn / 4, (float)(Display.getHeight() - Display.getHeight() / 10), (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 1.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 * 2 - this.warn / 4, (float)(Display.getHeight() - Display.getHeight() / 10), (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 1.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 * 3 - this.warn / 4, (float)(Display.getHeight() - Display.getHeight() / 10), (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 1.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX - Display.getWidth() / 4 * 1 - this.warn / 4, (float)(Display.getHeight() - Display.getHeight() / 10), (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 1.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX - Display.getWidth() / 4 * 2 - this.warn / 4, (float)(Display.getHeight() - Display.getHeight() / 10), (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 1.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX - Display.getWidth() / 4 * 3 - this.warn / 4, (float)(Display.getHeight() - Display.getHeight() / 10), (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 1.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX - Display.getWidth() / 4 * 4 - this.warn / 4, (float)(Display.getHeight() - Display.getHeight() / 10), (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 1.0f, 0.0f, this.a }, this.rotation);
            }
            if (this.x > 100000.0f && this.x < 105000.0f) {
                TextureLoader.warning.bind();
                GL11.glTexParameteri(3553, 10241, 9728);
                GL11.glTexParameteri(3553, 10240, 9728);
                Quads.QuadS(-Camera.scrollX + 0.0f + this.warn, 0.0f, (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 0.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 + this.warn, 0.0f, (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 0.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 * 2 + this.warn, 0.0f, (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 0.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 * 3 + this.warn, 0.0f, (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 0.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 * 4 + this.warn, 0.0f, (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 0.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 * 5 + this.warn, 0.0f, (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 0.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 * 6 + this.warn, 0.0f, (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 0.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 * 7 + this.warn, 0.0f, (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 0.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + 0.0f - this.warn / 4, (float)(Display.getHeight() - Display.getHeight() / 10), (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 0.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 - this.warn / 4, (float)(Display.getHeight() - Display.getHeight() / 10), (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 0.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 * 2 - this.warn / 4, (float)(Display.getHeight() - Display.getHeight() / 10), (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 0.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX + Display.getWidth() / 4 * 3 - this.warn / 4, (float)(Display.getHeight() - Display.getHeight() / 10), (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 0.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX - Display.getWidth() / 4 * 1 - this.warn / 4, (float)(Display.getHeight() - Display.getHeight() / 10), (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 0.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX - Display.getWidth() / 4 * 2 - this.warn / 4, (float)(Display.getHeight() - Display.getHeight() / 10), (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 0.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX - Display.getWidth() / 4 * 3 - this.warn / 4, (float)(Display.getHeight() - Display.getHeight() / 10), (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 0.0f, 0.0f, this.a }, this.rotation);
                Quads.QuadS(-Camera.scrollX - Display.getWidth() / 4 * 4 - this.warn / 4, (float)(Display.getHeight() - Display.getHeight() / 10), (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 10), new float[] { 1.0f, 0.0f, 0.0f, this.a }, this.rotation);
            }
        }
        this.texture.bind();
        GL11.glTexParameteri(3553, 10241, 9728);
        GL11.glTexParameteri(3553, 10240, 9728);
        Quads.QuadS(-Camera.scrollX + this.xa, this.y, this.w, this.h, this.color, this.rotation);
        TextureLoader.shield.bind();
        if (EntityPlayer.shield == 1) {
            GL11.glTexParameteri(3553, 10241, 9728);
            GL11.glTexParameteri(3553, 10240, 9728);
            Quads.QuadS(-Camera.scrollX + this.xa - this.w + this.w / 2.0f, this.y - this.h + this.h / 2.0f, this.w * 2.0f, this.h * 2.0f, Colors.blue25, this.rotation);
        }
        if (EntityPlayer.shield == 2) {
            GL11.glTexParameteri(3553, 10241, 9728);
            GL11.glTexParameteri(3553, 10240, 9728);
            Quads.QuadS(-Camera.scrollX + this.xa - this.w + this.w / 2.0f, this.y - this.h + this.h / 2.0f, this.w * 2.0f, this.h * 2.0f, Colors.blue50, this.rotation);
        }
        if (EntityPlayer.shield == 3) {
            GL11.glTexParameteri(3553, 10241, 9728);
            GL11.glTexParameteri(3553, 10240, 9728);
            Quads.QuadS(-Camera.scrollX + this.xa - this.w + this.w / 2.0f, this.y - this.h + this.h / 2.0f, this.w * 2.0f, this.h * 2.0f, Colors.blue, this.rotation);
        }
        if (EntityPlayer.shield == 4) {
            GL11.glTexParameteri(3553, 10241, 9728);
            GL11.glTexParameteri(3553, 10240, 9728);
            Quads.QuadS(-Camera.scrollX + this.xa - this.w + this.w / 2.0f, this.y - this.h + this.h / 2.0f, this.w * 2.0f, this.h * 2.0f, Colors.gold50, this.rotation);
        }
        if (EntityPlayer.shield == 5) {
            GL11.glTexParameteri(3553, 10241, 9728);
            GL11.glTexParameteri(3553, 10240, 9728);
            Quads.QuadS(-Camera.scrollX + this.xa - this.w + this.w / 2.0f, this.y - this.h + this.h / 2.0f, this.w * 2.0f, this.h * 2.0f, Colors.gold, this.rotation);
        }
        if (EntityPlayer.shield == 6) {
            GL11.glTexParameteri(3553, 10241, 9728);
            GL11.glTexParameteri(3553, 10240, 9728);
            Quads.QuadS(-Camera.scrollX + this.xa - this.w + this.w / 2.0f, this.y - this.h + this.h / 2.0f, this.w * 2.0f, this.h * 2.0f, Colors.pink50, this.rotation);
        }
        if (EntityPlayer.shield == 7) {
            GL11.glTexParameteri(3553, 10241, 9728);
            GL11.glTexParameteri(3553, 10240, 9728);
            Quads.QuadS(-Camera.scrollX + this.xa - this.w + this.w / 2.0f, this.y - this.h + this.h / 2.0f, this.w * 2.0f, this.h * 2.0f, Colors.pink, this.rotation);
        }
        if (EntityManager.Extra) {
            if (BackShip.aim) {
                EntityPlayer.alpha += 0.02f;
            }
        }
        else if (BackShip.aim) {
            EntityPlayer.alpha += 0.01f;
        }
        if (BackShip.aim) {
            TextureLoader.backshipCursor.bind();
            GL11.glTexParameteri(3553, 10241, 9728);
            GL11.glTexParameteri(3553, 10240, 9728);
            Quads.QuadS(-Camera.scrollX + this.xa, this.y, this.w, this.h, new float[] { 1.0f, 0.0f, 0.0f, EntityPlayer.alpha }, (float)(this.r * 5));
            EntityPlayer.xl = this.xa;
            EntityPlayer.yl = (int)this.y;
        }
        if (BackShip.lock) {
            TextureLoader.backshipCursor.bind();
            GL11.glTexParameteri(3553, 10241, 9728);
            GL11.glTexParameteri(3553, 10240, 9728);
            Quads.QuadS(-Camera.scrollX + EntityPlayer.xl, (float)EntityPlayer.yl, this.w, this.h, new float[] { 1.0f, 0.0f, 0.0f, EntityPlayer.alpha }, (float)(this.r * 5));
        }
    }
    
    @Override
    protected void light() {
        if (EntityPlayer.shield >= 4 && EntityPlayer.shield <= 5) {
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
        else if (EntityPlayer.shield > 5) {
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
