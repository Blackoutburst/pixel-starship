package Graphics;

import org.newdawn.slick.opengl.*;
import Game.*;

public class TextureLoader
{
    public static Texture backshipLazer;
    public static Texture pauseBG;
    public static Texture asteroid;
    public static Texture power;
    public static Texture goldPower;
    public static Texture shield;
    public static Texture goldShield;
    public static Texture point;
    public static Texture powerDown;
    public static Texture machinegun;
    public static Texture shotgun;
    public static Texture backship;
    public static Texture player;
    public static Texture lazer;
    public static Texture shieldItem;
    public static Texture backshipCursor;
    public static Texture warning;
    public static Texture light;
    public static Texture projectile;
    public static Texture particle;
    public static Texture background;
    public static Texture ia;
    public static Texture sound;
    public static Texture sniper;
    public static Texture xPoint;
    public static Texture ultimatePower;
    public static Texture ultimateShield;
    public static Texture lang;
    public static Texture light2;
    
    public static void load() {
        TextureLoader.backshipLazer = Loader.loadPNG("res/backshipLazer");
        TextureLoader.pauseBG = Loader.loadPNG("res/texture");
        TextureLoader.asteroid = Loader.loadPNG("res/asteroid");
        TextureLoader.power = Loader.loadPNG("res/power");
        TextureLoader.goldPower = Loader.loadPNG("res/goldPower");
        TextureLoader.shield = Loader.loadPNG("res/shield");
        TextureLoader.goldShield = Loader.loadPNG("res/goldShield");
        TextureLoader.point = Loader.loadPNG("res/point");
        TextureLoader.powerDown = Loader.loadPNG("res/powerDown");
        TextureLoader.machinegun = Loader.loadPNG("res/machinegun");
        TextureLoader.shotgun = Loader.loadPNG("res/shotgun");
        TextureLoader.backship = Loader.loadPNG("res/backship");
        TextureLoader.player = Loader.loadPNG("res/player");
        TextureLoader.lazer = Loader.loadPNG("res/lazer");
        TextureLoader.shieldItem = Loader.loadPNG("res/shieldItem");
        TextureLoader.backshipCursor = Loader.loadPNG("res/backshipCursor");
        TextureLoader.warning = Loader.loadPNG("res/warning");
        TextureLoader.light = Loader.loadPNG("res/light");
        TextureLoader.projectile = Loader.loadPNG("res/projectile");
        TextureLoader.particle = Loader.loadPNG("res/particle");
        TextureLoader.background = Loader.loadPNG("res/background");
        TextureLoader.ia = Loader.loadPNG("res/ia");
        TextureLoader.sound = Loader.loadPNG("res/soundIcons");
        TextureLoader.sniper = Loader.loadPNG("res/sniper");
        TextureLoader.xPoint = Loader.loadPNG("res/xPoint");
        TextureLoader.ultimatePower = Loader.loadPNG("res/ultimatePower");
        TextureLoader.ultimateShield = Loader.loadPNG("res/ultimateShield");
        TextureLoader.lang = Loader.loadPNG("res/language");
        TextureLoader.light2 = Loader.loadPNG("res/light2");
    }
}
