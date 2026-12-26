package Entity;

import Projectiles.*;
import org.newdawn.slick.opengl.*;
import org.lwjgl.input.*;
import java.util.*;
import org.lwjgl.opengl.*;
import Graphics.*;
import Game.*;
import org.newdawn.slick.*;

public class EntityManager
{
    private static PlaySong song;
    public static List<Entity> entities;
    public static List<Entity> Items;
    public static List<Entity> Enemy;
    public static List<Entity> Button;
    public static List<Entity> asteroids;
    private static Random rand;
    private static int x;
    private static int y;
    private static int hp;
    private static int r;
    private static int xa;
    private static int ya;
    private static int addMoreShip;
    public static boolean InMenu;
    public static boolean Controles;
    public static boolean IAon;
    public static boolean Extra;
    public static boolean pause;
    
    static {
        EntityManager.song = new PlaySong();
        EntityManager.entities = new ArrayList<Entity>();
        EntityManager.Items = new ArrayList<Entity>();
        EntityManager.Enemy = new ArrayList<Entity>();
        EntityManager.Button = new ArrayList<Entity>();
        EntityManager.asteroids = new ArrayList<Entity>();
        EntityManager.rand = new Random();
        EntityManager.addMoreShip = 0;
        EntityManager.InMenu = true;
        EntityManager.Controles = false;
    }
    
    public static void reset() {
        EntityPlayer.save = false;
        IA.save = false;
        EntityManager.Extra = false;
        EntityManager.pause = false;
        EntityManager.Items.clear();
        EntityManager.asteroids.clear();
        EntityManager.entities.clear();
        EntityManager.Enemy.clear();
        EntityManager.Button.clear();
        ProjectilesManager.BSprojectiles.clear();
        ProjectilesManager.Eprojectiles.clear();
        ProjectilesManager.projectiles.clear();
        ProjectilesManager.projectilesIA.clear();
        Camera.scrollX = 0.0f;
        Camera.x = 0.0f;
        IA.dead = false;
        EntityPlayer.dead = false;
        Camera.x2 = 0.0f;
        EntityPlayer.score = 0;
        EntityPlayer.shield = 0;
        Camera.speed = 0.0f;
        EntityPlayer.up = 0;
        BackShip.lock = false;
        BackShip.aim = false;
        IA.score = 0;
        IA.shield = 0;
        IA.up = 0;
    }
    
    public static void init() {
        EntityManager.IAon = false;
        reset();
        EntityManager.InMenu = true;
        EntityManager.Button.add(new PlayButton(null, 0.0f, 0.0f, 0.0f, 0.0f, null, false, 0.0f));
        EntityManager.Button.add(new IAPlayButton(null, 0.0f, 0.0f, 0.0f, 0.0f, null, false, 0.0f));
        EntityManager.Button.add(new ExtraPlayButton(null, 0.0f, 0.0f, 0.0f, 0.0f, null, false, 0.0f));
        EntityManager.Button.add(new ControlsButton(null, 0.0f, 0.0f, 0.0f, 0.0f, null, false, 0.0f));
        EntityManager.Button.add(new ExitButton(null, 0.0f, 0.0f, 0.0f, 0.0f, null, false, 0.0f));
        EntityManager.Button.add(new SoundButton(TextureLoader.sound, 0.0f, 0.0f, 0.0f, 0.0f, null, false, 0.0f));
        EntityManager.Button.add(new SongButton(TextureLoader.sound, 0.0f, 0.0f, 0.0f, 0.0f, null, false, 0.0f));
        EntityManager.Button.add(new LangButton(TextureLoader.lang, 0.0f, 0.0f, 0.0f, 0.0f, null, false, 0.0f));
        EntityManager.Button.add(new MyButton(null, 0.0f, 0.0f, 0.0f, 0.0f, null, false, 0.0f));
        for (int i = 0; i < 20; ++i) {
            EntityManager.x = EntityManager.rand.nextInt(Display.getWidth());
            EntityManager.y = EntityManager.rand.nextInt(Display.getHeight());
            EntityManager.hp = EntityManager.rand.nextInt(5);
            EntityManager.r = EntityManager.rand.nextInt(7) - 5;
            EntityManager.xa = EntityManager.rand.nextInt(3) - 1;
            EntityManager.ya = EntityManager.rand.nextInt(3) - 1;
            addE(new MenuAsteroid(TextureLoader.asteroid, EntityManager.x, EntityManager.y, Display.getHeight() / 18 + Display.getHeight() / 18 / 5 * EntityManager.hp, Display.getHeight() / 18 + Display.getHeight() / 18 / 5 * EntityManager.hp, Colors.white, false, EntityManager.hp + 1, EntityManager.hp + 1, EntityManager.r, 0, 0, 0, 0, false, 0, EntityManager.xa, EntityManager.ya));
        }
        if (!SongButton.mute) {
            PlaySong.extra.stop();
            PlaySong.game.stop();
            EntityManager.song.menu();
        }
    }
    
    public static void loadControls() {
        EntityManager.Controles = true;
        EntityManager.Button.clear();
        EntityManager.Button.add(new LightButton(null, 0.0f, 0.0f, 0.0f, 0.0f, null, false, 0.0f));
        EntityManager.Button.add(new ExitControlsButton(null, 0.0f, 0.0f, 0.0f, 0.0f, null, false, 0.0f));
    }
    
    public static void removeControls() {
        EntityManager.Controles = false;
        EntityManager.Button.clear();
        EntityManager.Button.add(new PlayButton(null, 0.0f, 0.0f, 0.0f, 0.0f, null, false, 0.0f));
        EntityManager.Button.add(new IAPlayButton(null, 0.0f, 0.0f, 0.0f, 0.0f, null, false, 0.0f));
        EntityManager.Button.add(new ExtraPlayButton(null, 0.0f, 0.0f, 0.0f, 0.0f, null, false, 0.0f));
        EntityManager.Button.add(new ControlsButton(null, 0.0f, 0.0f, 0.0f, 0.0f, null, false, 0.0f));
        EntityManager.Button.add(new ExitButton(null, 0.0f, 0.0f, 0.0f, 0.0f, null, false, 0.0f));
        EntityManager.Button.add(new SoundButton(TextureLoader.sound, 0.0f, 0.0f, 0.0f, 0.0f, null, false, 0.0f));
        EntityManager.Button.add(new SongButton(TextureLoader.sound, 0.0f, 0.0f, 0.0f, 0.0f, null, false, 0.0f));
        EntityManager.Button.add(new LangButton(TextureLoader.lang, 0.0f, 0.0f, 0.0f, 0.0f, null, false, 0.0f));
        EntityManager.Button.add(new MyButton(null, 0.0f, 0.0f, 0.0f, 0.0f, null, false, 0.0f));
    }
    
    public static void StartGame() {
        reset();
        EntityManager.InMenu = false;
        EntityManager.y = EntityManager.rand.nextInt(Display.getHeight() - Display.getHeight() / 18 * 3);
        EntityManager.Items.add(new PowerUp(TextureLoader.power, 20000, EntityManager.y, Display.getHeight() / 18 * 3, Display.getHeight() / 18 * 3, false, 20000, EntityManager.y, 0, 0, false, 0, 0));
        EntityManager.x = EntityManager.rand.nextInt(25001) + 75000;
        EntityManager.y = EntityManager.rand.nextInt(Display.getHeight() - Display.getHeight() / 18 * 3);
        EntityManager.Items.add(new GoldPower(TextureLoader.goldPower, EntityManager.x, EntityManager.y, Display.getHeight() / 18 * 3, Display.getHeight() / 18 * 3, false, EntityManager.x, EntityManager.y, 0, 0, false, 0, 0));
        EntityManager.x = EntityManager.rand.nextInt(100001) + 300000;
        EntityManager.y = EntityManager.rand.nextInt(Display.getHeight() - Display.getHeight() / 18 * 3);
        EntityManager.Items.add(new UltimatePower(TextureLoader.ultimatePower, EntityManager.x, EntityManager.y, Display.getHeight() / 18 * 3, Display.getHeight() / 18 * 3, false, EntityManager.x, EntityManager.y, 0, 0, false, 0, 0));
        EntityManager.y = EntityManager.rand.nextInt(Display.getHeight() - Display.getHeight() / 18 * 3);
        EntityManager.Items.add(new Shield(TextureLoader.shieldItem, 10000, EntityManager.y, Display.getHeight() / 18 * 3, Display.getHeight() / 18 * 3, false, 10000, EntityManager.y, 0, 0, false, 0, 0));
        EntityManager.x = EntityManager.rand.nextInt(25001) + 50000;
        EntityManager.y = EntityManager.rand.nextInt(Display.getHeight() - Display.getHeight() / 18 * 3);
        EntityManager.Items.add(new GoldShield(TextureLoader.goldShield, EntityManager.x, EntityManager.y, Display.getHeight() / 18 * 3, Display.getHeight() / 18 * 3, false, EntityManager.x, EntityManager.y, 0, 0, false, 0, 0));
        EntityManager.x = EntityManager.rand.nextInt(75001) + 150000;
        EntityManager.y = EntityManager.rand.nextInt(Display.getHeight() - Display.getHeight() / 18 * 3);
        EntityManager.Items.add(new UltimateShield(TextureLoader.ultimateShield, EntityManager.x, EntityManager.y, Display.getHeight() / 18 * 3, Display.getHeight() / 18 * 3, false, EntityManager.x, EntityManager.y, 0, 0, false, 0, 0));
        EntityManager.x = EntityManager.rand.nextInt(4651) + 2850;
        EntityManager.y = EntityManager.rand.nextInt(Display.getHeight() - Display.getHeight() / 18 * 3);
        EntityManager.Items.add(new Point(TextureLoader.point, EntityManager.x, EntityManager.y, Display.getHeight() / 18 * 3, Display.getHeight() / 18 * 3, false, EntityManager.x, EntityManager.y, 0, 0, false, 0, 0));
        EntityManager.x = EntityManager.rand.nextInt(46501) + 28500;
        EntityManager.y = EntityManager.rand.nextInt(Display.getHeight() - Display.getHeight() / 18 * 3);
        EntityManager.Items.add(new XPoint(TextureLoader.xPoint, EntityManager.x, EntityManager.y, Display.getHeight() / 18 * 3, Display.getHeight() / 18 * 3, false, EntityManager.x, EntityManager.y, 0, 0, false, 0, 0));
        EntityManager.x = EntityManager.rand.nextInt(50001) + 100000;
        EntityManager.y = EntityManager.rand.nextInt(Display.getHeight() - Display.getHeight() / 18 * 3);
        EntityManager.asteroids.add(new PowerDown(TextureLoader.powerDown, EntityManager.x, EntityManager.y, Display.getHeight() / 18 * 3, Display.getHeight() / 18 * 3, false, EntityManager.x, EntityManager.y, 0, 0, false, 0, 0));
        for (int i = 0; i < 50; ++i) {
            EntityManager.x = EntityManager.rand.nextInt(4651) + 2850;
            EntityManager.y = EntityManager.rand.nextInt(Display.getHeight());
            EntityManager.hp = EntityManager.rand.nextInt(5);
            EntityManager.r = EntityManager.rand.nextInt(7) - 5;
            EntityManager.xa = EntityManager.rand.nextInt(3) - 1;
            EntityManager.ya = EntityManager.rand.nextInt(3) - 1;
            EntityManager.asteroids.add(new Asteroid(TextureLoader.asteroid, EntityManager.x, EntityManager.y, Display.getHeight() / 18 + Display.getHeight() / 18 / 5 * EntityManager.hp, Display.getHeight() / 18 + Display.getHeight() / 18 / 5 * EntityManager.hp, Colors.white, false, EntityManager.hp + 1, EntityManager.hp + 1, EntityManager.r, 0, 0, 0, 0, false, 0, EntityManager.xa, EntityManager.ya));
        }
        for (int i = 0; i < 10; ++i) {
            EntityManager.x = EntityManager.rand.nextInt(50001) + 50000;
            EntityManager.y = EntityManager.rand.nextInt(Display.getHeight());
            EntityManager.Enemy.add(new MachineGunEnemy(TextureLoader.machinegun, EntityManager.x, EntityManager.y, Display.getHeight() / 12, Display.getHeight() / 12, Colors.white, false, 5, 5, 0, 0, 0, 0, 0, false, 0, 0, 0));
            EntityManager.x = EntityManager.rand.nextInt(50001) + 50000;
            EntityManager.y = EntityManager.rand.nextInt(Display.getHeight());
            EntityManager.Enemy.add(new ShotGunEnemy(TextureLoader.shotgun, EntityManager.x, EntityManager.y, Display.getHeight() / 12, Display.getHeight() / 12, Colors.white, false, 5, 5, 0, 0, 0, 0, 0, false, 0, 0, 0));
        }
        addE(new BackShip(TextureLoader.backship, 0.0f, 0.0f, (float)(Display.getWidth() / 9), (float)Display.getHeight(), false, 0, 0));
        if (EntityManager.IAon) {
            addE(new IA(TextureLoader.ia, (float)(Display.getWidth() / 4 - Display.getHeight() / 12 / 2), (float)(Display.getHeight() / 2 - Display.getHeight() / 12 / 2), (float)(Display.getHeight() / 12), (float)(Display.getHeight() / 12), Colors.white, false, 0.0f));
        }
        addE(new EntityPlayer(TextureLoader.player, (float)(Display.getWidth() / 4 - Display.getHeight() / 12 / 2), (float)(Display.getHeight() / 2 - Display.getHeight() / 12 / 2), (float)(Display.getHeight() / 12), (float)(Display.getHeight() / 12), Colors.white, false, 0.0f));
        if (!SongButton.mute) {
            PlaySong.extra.stop();
            PlaySong.menu.stop();
            EntityManager.song.game();
        }
    }
    
    public static void StartExtraGame() {
        reset();
        EntityPlayer.shield = 1;
        EntityPlayer.up = 2;
        EntityManager.InMenu = false;
        EntityManager.Extra = true;
        EntityManager.x = EntityManager.rand.nextInt(25001) + 75000;
        EntityManager.y = EntityManager.rand.nextInt(Display.getHeight() - Display.getHeight() / 18 * 3);
        EntityManager.Items.add(new GoldPower(TextureLoader.goldPower, EntityManager.x, EntityManager.y, Display.getHeight() / 18 * 3, Display.getHeight() / 18 * 3, false, EntityManager.x, EntityManager.y, 0, 0, false, 0, 0));
        EntityManager.x = EntityManager.rand.nextInt(25001) + 50000;
        EntityManager.y = EntityManager.rand.nextInt(Display.getHeight() - Display.getHeight() / 18 * 3);
        EntityManager.Items.add(new GoldShield(TextureLoader.goldShield, EntityManager.x, EntityManager.y, Display.getHeight() / 18 * 3, Display.getHeight() / 18 * 3, false, EntityManager.x, EntityManager.y, 0, 0, false, 0, 0));
        EntityManager.x = EntityManager.rand.nextInt(50001) + 100000;
        EntityManager.y = EntityManager.rand.nextInt(Display.getHeight() - Display.getHeight() / 18 * 3);
        EntityManager.Items.add(new UltimateShield(TextureLoader.ultimateShield, EntityManager.x, EntityManager.y, Display.getHeight() / 18 * 3, Display.getHeight() / 18 * 3, false, EntityManager.x, EntityManager.y, 0, 0, false, 0, 0));
        EntityManager.x = EntityManager.rand.nextInt(75001) + 225000;
        EntityManager.y = EntityManager.rand.nextInt(Display.getHeight() - Display.getHeight() / 18 * 3);
        EntityManager.Items.add(new UltimatePower(TextureLoader.ultimatePower, EntityManager.x, EntityManager.y, Display.getHeight() / 18 * 3, Display.getHeight() / 18 * 3, false, EntityManager.x, EntityManager.y, 0, 0, false, 0, 0));
        for (int i = 0; i < 2; ++i) {
            EntityManager.y = EntityManager.rand.nextInt(Display.getHeight() - Display.getHeight() / 18 * 3);
            EntityManager.Items.add(new PowerUp(TextureLoader.power, 20000, EntityManager.y, Display.getHeight() / 18 * 3, Display.getHeight() / 18 * 3, false, 20000, EntityManager.y, 0, 0, false, 0, 0));
            EntityManager.y = EntityManager.rand.nextInt(Display.getHeight() - Display.getHeight() / 18 * 3);
            EntityManager.Items.add(new Shield(TextureLoader.shieldItem, 10000, EntityManager.y, Display.getHeight() / 18 * 3, Display.getHeight() / 18 * 3, false, 10000, EntityManager.y, 0, 0, false, 0, 0));
            EntityManager.x = EntityManager.rand.nextInt(4651) + 2850;
            EntityManager.y = EntityManager.rand.nextInt(Display.getHeight() - Display.getHeight() / 18 * 3);
            EntityManager.Items.add(new Point(TextureLoader.point, EntityManager.x, EntityManager.y, Display.getHeight() / 18 * 3, Display.getHeight() / 18 * 3, false, EntityManager.x, EntityManager.y, 0, 0, false, 0, 0));
            EntityManager.x = EntityManager.rand.nextInt(46501) + 28500;
            EntityManager.y = EntityManager.rand.nextInt(Display.getHeight() - Display.getHeight() / 18 * 3);
            EntityManager.Items.add(new XPoint(TextureLoader.xPoint, EntityManager.x, EntityManager.y, Display.getHeight() / 18 * 3, Display.getHeight() / 18 * 3, false, EntityManager.x, EntityManager.y, 0, 0, false, 0, 0));
        }
        for (int i = 0; i < 4; ++i) {
            EntityManager.x = EntityManager.rand.nextInt(50001) + 100000;
            EntityManager.y = EntityManager.rand.nextInt(Display.getHeight() - Display.getHeight() / 18 * 3);
            EntityManager.asteroids.add(new PowerDown(TextureLoader.powerDown, EntityManager.x, EntityManager.y, Display.getHeight() / 18 * 3, Display.getHeight() / 18 * 3, false, EntityManager.x, EntityManager.y, 0, 0, false, 0, 0));
        }
        for (int i = 0; i < 60; ++i) {
            EntityManager.x = EntityManager.rand.nextInt(4651) + 2850;
            EntityManager.y = EntityManager.rand.nextInt(Display.getHeight());
            EntityManager.hp = EntityManager.rand.nextInt(5);
            EntityManager.r = EntityManager.rand.nextInt(7) - 5;
            EntityManager.xa = EntityManager.rand.nextInt(3) - 1;
            EntityManager.ya = EntityManager.rand.nextInt(3) - 1;
            EntityManager.asteroids.add(new Asteroid(TextureLoader.asteroid, EntityManager.x, EntityManager.y, Display.getHeight() / 18 + Display.getHeight() / 18 / 5 * EntityManager.hp, Display.getHeight() / 18 + Display.getHeight() / 18 / 5 * EntityManager.hp, Colors.white, false, EntityManager.hp + 1, EntityManager.hp + 1, EntityManager.r, 0, 0, 0, 0, false, 0, EntityManager.xa, EntityManager.ya));
        }
        for (int i = 0; i < 7; ++i) {
            EntityManager.x = EntityManager.rand.nextInt(75001) + 25000;
            EntityManager.y = EntityManager.rand.nextInt(Display.getHeight());
            EntityManager.Enemy.add(new MachineGunEnemy(TextureLoader.machinegun, EntityManager.x, EntityManager.y, Display.getHeight() / 12, Display.getHeight() / 12, Colors.white, false, 5, 5, 0, 0, 0, 0, 0, false, 0, 0, 0));
            EntityManager.x = EntityManager.rand.nextInt(75001) + 25000;
            EntityManager.y = EntityManager.rand.nextInt(Display.getHeight());
            EntityManager.Enemy.add(new ShotGunEnemy(TextureLoader.shotgun, EntityManager.x, EntityManager.y, Display.getHeight() / 12, Display.getHeight() / 12, Colors.white, false, 5, 5, 0, 0, 0, 0, 0, false, 0, 0, 0));
            EntityManager.x = EntityManager.rand.nextInt(75001) + 25000;
            EntityManager.y = EntityManager.rand.nextInt(Display.getHeight());
            EntityManager.Enemy.add(new SniperEnemy(TextureLoader.sniper, EntityManager.x, EntityManager.y, Display.getHeight() / 12, Display.getHeight() / 12, Colors.white, false, 5, 5, 0, 0, 0, 0, 0, false, 0, 0, 0));
        }
        addE(new BackShip(TextureLoader.backship, 0.0f, 0.0f, (float)(Display.getWidth() / 9), (float)Display.getHeight(), false, 0, 0));
        addE(new EntityPlayer(TextureLoader.player, (float)(Display.getWidth() / 4 - Display.getHeight() / 12 / 2), (float)(Display.getHeight() / 2 - Display.getHeight() / 12 / 2), (float)(Display.getHeight() / 12), (float)(Display.getHeight() / 12), Colors.white, false, 0.0f));
        if (!SongButton.mute) {
            PlaySong.game.stop();
            PlaySong.menu.stop();
            EntityManager.song.extra();
        }
    }
    
    public static void StartIAGame() {
        EntityManager.IAon = true;
        StartGame();
    }
    
    public static void update() {
        if (EntityManager.Extra) {
            if (EntityPlayer.score > 1000 + EntityManager.addMoreShip * 1000) {
                ++EntityManager.addMoreShip;
                for (int i = 0; i < 2; ++i) {
                    EntityManager.x = EntityManager.rand.nextInt(50001) + 50000;
                    EntityManager.y = EntityManager.rand.nextInt(Display.getHeight());
                    EntityManager.Enemy.add(new MachineGunEnemy(TextureLoader.machinegun, EntityManager.x, EntityManager.y, Display.getHeight() / 12, Display.getHeight() / 12, Colors.white, false, 5, 5, 0, 0, 0, 0, 0, false, 0, 0, 0));
                    EntityManager.x = EntityManager.rand.nextInt(50001) + 50000;
                    EntityManager.y = EntityManager.rand.nextInt(Display.getHeight());
                    EntityManager.Enemy.add(new ShotGunEnemy(TextureLoader.shotgun, EntityManager.x, EntityManager.y, Display.getHeight() / 12, Display.getHeight() / 12, Colors.white, false, 5, 5, 0, 0, 0, 0, 0, false, 0, 0, 0));
                    EntityManager.x = EntityManager.rand.nextInt(50001) + 50000;
                    EntityManager.y = EntityManager.rand.nextInt(Display.getHeight());
                    EntityManager.Enemy.add(new SniperEnemy(TextureLoader.sniper, EntityManager.x, EntityManager.y, Display.getHeight() / 12, Display.getHeight() / 12, Colors.white, false, 5, 5, 0, 0, 0, 0, 0, false, 0, 0, 0));
                }
            }
        }
        else if (EntityPlayer.score > 2000 + EntityManager.addMoreShip * 1000) {
            ++EntityManager.addMoreShip;
            EntityManager.x = EntityManager.rand.nextInt(50001) + 50000;
            EntityManager.y = EntityManager.rand.nextInt(Display.getHeight());
            EntityManager.Enemy.add(new MachineGunEnemy(TextureLoader.machinegun, EntityManager.x, EntityManager.y, Display.getHeight() / 12, Display.getHeight() / 12, Colors.white, false, 5, 5, 0, 0, 0, 0, 0, false, 0, 0, 0));
            EntityManager.x = EntityManager.rand.nextInt(50001) + 50000;
            EntityManager.y = EntityManager.rand.nextInt(Display.getHeight());
            EntityManager.Enemy.add(new ShotGunEnemy(TextureLoader.shotgun, EntityManager.x, EntityManager.y, Display.getHeight() / 12, Display.getHeight() / 12, Colors.white, false, 5, 5, 0, 0, 0, 0, 0, false, 0, 0, 0));
        }
        if (!EntityManager.pause && Keyboard.isKeyDown(1) && !EntityManager.InMenu) {
            EntityManager.pause = true;
            EntityManager.Button.add(new ContinueButton(null, 0.0f, 0.0f, (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 8), Colors.white, false, 0.0f));
            EntityManager.Button.add(new PauseExitButton(null, 0.0f, 0.0f, (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 8), Colors.white, false, 0.0f));
            MenuKeyboard.position = 0;
        }
        try {
            if (!EntityManager.pause && Controllers.getController(MenuKeyboard.index).isButtonPressed(9) && !EntityManager.InMenu) {
                EntityManager.pause = true;
                EntityManager.Button.add(new ContinueButton(null, 0.0f, 0.0f, (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 8), Colors.white, false, 0.0f));
                EntityManager.Button.add(new PauseExitButton(null, 0.0f, 0.0f, (float)(Display.getWidth() / 4), (float)(Display.getHeight() / 8), Colors.white, false, 0.0f));
                MenuKeyboard.position = 0;
            }
        }
        catch (Exception ex) {}
        for (final Entity e : EntityManager.asteroids) {
            if (!EntityManager.pause) {
                e.update();
            }
        }
        try {
            for (final Entity e : EntityManager.entities) {
                if (!EntityManager.pause) {
                    e.update();
                }
            }
        }
        catch (Exception ex2) {}
        for (final Entity e : EntityManager.Enemy) {
            if (!EntityManager.pause) {
                e.update();
            }
        }
        for (final Entity j : EntityManager.Items) {
            if (!EntityManager.pause) {
                j.update();
            }
        }
        try {
            for (final Entity b : EntityManager.Button) {
                b.update();
            }
        }
        catch (Exception ex3) {}
    }
    
    public static void render() {
        for (final Entity e : EntityManager.asteroids) {
            if ((e.x + e.w > -Camera.scrollX && e.x < -Camera.scrollX + Display.getWidth() && e.y + e.h > 0.0f && e.y < Display.getHeight()) || (e.initialX + e.w > -Camera.scrollX && e.initialX < -Camera.scrollX + Display.getWidth() && e.initialY + e.h > 0.0f && e.initialY < Display.getHeight())) {
                GL11.glTexParameteri(3553, 10241, 9728);
                GL11.glTexParameteri(3553, 10240, 9728);
                e.render();
            }
        }
        for (final Entity e : EntityManager.entities) {
            if ((e.x + e.w > -Camera.scrollX && e.x < -Camera.scrollX + Display.getWidth() && e.y + e.h > 0.0f && e.y < Display.getHeight()) || (e.initialX + e.w > -Camera.scrollX && e.initialX < -Camera.scrollX + Display.getWidth() && e.initialY + e.h > 0.0f && e.initialY < Display.getHeight())) {
                GL11.glTexParameteri(3553, 10241, 9728);
                GL11.glTexParameteri(3553, 10240, 9728);
                e.render();
            }
        }
        for (final Entity e : EntityManager.Enemy) {
            if ((e.x + e.w > -Camera.scrollX && e.x < -Camera.scrollX + Display.getWidth() && e.y + e.h > 0.0f && e.y < Display.getHeight()) || (e.initialX + e.w > -Camera.scrollX && e.initialX < -Camera.scrollX + Display.getWidth() && e.initialY + e.h > 0.0f && e.initialY < Display.getHeight())) {
                GL11.glTexParameteri(3553, 10241, 9728);
                GL11.glTexParameteri(3553, 10240, 9728);
                e.render();
            }
        }
        for (final Entity e : EntityManager.Items) {
            if ((e.x + e.w > -Camera.scrollX && e.x < -Camera.scrollX + Display.getWidth() && e.y + e.h > 0.0f && e.y < Display.getHeight()) || (e.initialX + e.w > -Camera.scrollX && e.initialX < -Camera.scrollX + Display.getWidth() && e.initialY + e.h > 0.0f && e.initialY < Display.getHeight())) {
                GL11.glTexParameteri(3553, 10241, 9728);
                GL11.glTexParameteri(3553, 10240, 9728);
                e.render();
            }
        }
        if (EntityManager.pause) {
            TextureLoader.pauseBG.bind();
            Quads.QuadS(-Camera.scrollX, 0.0f, (float)Display.getWidth(), (float)Display.getHeight(), new float[] { 0.0f, 0.0f, 0.0f, 0.5f }, 0.0f);
        }
        try {
            for (final Entity b : EntityManager.Button) {
                GL11.glTexParameteri(3553, 10241, 9728);
                GL11.glTexParameteri(3553, 10240, 9728);
                b.render();
            }
        }
        catch (Exception ex) {}
        if (EntityManager.Controles) {
            if (LangButton.lang.equals("FR")) {
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 4 - Loader.text.getWidth("Clavier") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 - Loader.text.getHeight() * 3), "Clavier", Color.white);
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 4 - Loader.text.getWidth("Bouger : Z | Q | S | D") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 - Loader.text.getHeight() * 2), "Bouger : Z | Q | S | D", Color.white);
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 4 - Loader.text.getWidth("Tirer : Maj droit") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 - Loader.text.getHeight()), "Tirer : Maj droit", Color.white);
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 4 - Loader.text.getWidth("Pause : Echap") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2), "Pause : Echap", Color.white);
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 4 - Loader.text.getWidth("Ralentire : Maj gauche") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 + Loader.text.getHeight()), "Ralentire : Maj gauche", Color.white);
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 4 - Loader.text.getWidth("Relancer : R") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 + Loader.text.getHeight() * 2), "Relancer : R", Color.white);
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 4 * 3 - Loader.text.getWidth("Manette") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 - Loader.text.getHeight() * 3), "Manette", Color.white);
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 4 * 3 - Loader.text.getWidth("Bouger : Joystick gauche") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 - Loader.text.getHeight() * 2), "Bouger : Joystick gauche", Color.white);
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 4 * 3 - Loader.text.getWidth("Tirer : A") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 - Loader.text.getHeight()), "Tirer : A", Color.white);
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 4 * 3 - Loader.text.getWidth("Pause : Start") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2), "Pause : Start", Color.white);
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 4 * 3 - Loader.text.getWidth("Relancer : B") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 + Loader.text.getHeight()), "Relancer : B", Color.white);
            }
            else {
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 4 - Loader.text.getWidth("Keyboard") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 - Loader.text.getHeight() * 3), "Keyboard", Color.white);
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 4 - Loader.text.getWidth("Move : W | A | S | D") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 - Loader.text.getHeight() * 2), "Move : W | A | S | D", Color.white);
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 4 - Loader.text.getWidth("Shoot : Right shift") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 - Loader.text.getHeight()), "Shoot : Right shift", Color.white);
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 4 - Loader.text.getWidth("Pause : Escape") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2), "Pause : Escape", Color.white);
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 4 - Loader.text.getWidth("Slow : Left shift") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 + Loader.text.getHeight()), "Slow : Left shift", Color.white);
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 4 - Loader.text.getWidth("Restart : R") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 + Loader.text.getHeight() * 2), "Restart : R", Color.white);
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 4 * 3 - Loader.text.getWidth("Controller") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 - Loader.text.getHeight() * 3), "Controller", Color.white);
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 4 * 3 - Loader.text.getWidth("Move : Left joystick") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 - Loader.text.getHeight() * 2), "Move : Left joystick", Color.white);
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 4 * 3 - Loader.text.getWidth("Shoot : A") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 - Loader.text.getHeight()), "Shoot : A", Color.white);
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 4 * 3 - Loader.text.getWidth("Pause : Start") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2), "Pause : Start", Color.white);
                Loader.text.drawString(-Camera.scrollX + Display.getWidth() / 4 * 3 - Loader.text.getWidth("Restart : B") / 2, (float)(Display.getHeight() / 2 - Loader.text.getHeight() / 2 + Loader.text.getHeight()), "Restart : B", Color.white);
            }
        }
    }
    
    public static void light() {
        for (final Entity e : EntityManager.asteroids) {
            if ((e.x + e.w > -Camera.scrollX && e.x < -Camera.scrollX + Display.getWidth() && e.y + e.h > 0.0f && e.y < Display.getHeight()) || (e.initialX + e.w > -Camera.scrollX && e.initialX < -Camera.scrollX + Display.getWidth() && e.initialY + e.h > 0.0f && e.initialY < Display.getHeight())) {
                e.light();
            }
        }
        for (final Entity e : EntityManager.entities) {
            if ((e.x + e.w > -Camera.scrollX && e.x < -Camera.scrollX + Display.getWidth() && e.y + e.h > 0.0f && e.y < Display.getHeight()) || (e.initialX + e.w > -Camera.scrollX && e.initialX < -Camera.scrollX + Display.getWidth() && e.initialY + e.h > 0.0f && e.initialY < Display.getHeight())) {
                e.light();
            }
        }
        for (final Entity e : EntityManager.Enemy) {
            if ((e.x + e.w > -Camera.scrollX && e.x < -Camera.scrollX + Display.getWidth() && e.y + e.h > 0.0f && e.y < Display.getHeight()) || (e.initialX + e.w > -Camera.scrollX && e.initialX < -Camera.scrollX + Display.getWidth() && e.initialY + e.h > 0.0f && e.initialY < Display.getHeight())) {
                e.light();
            }
        }
        for (final Entity e : EntityManager.Items) {
            if ((e.x + e.w > -Camera.scrollX && e.x < -Camera.scrollX + Display.getWidth() && e.y + e.h > 0.0f && e.y < Display.getHeight()) || (e.initialX + e.w > -Camera.scrollX && e.initialX < -Camera.scrollX + Display.getWidth() && e.initialY + e.h > 0.0f && e.initialY < Display.getHeight())) {
                e.light();
            }
        }
    }
    
    public static void addE(final Entity e) {
        EntityManager.entities.add(e);
    }
}
