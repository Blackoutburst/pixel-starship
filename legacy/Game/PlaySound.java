package Game;

import javax.sound.sampled.*;

public class PlaySound
{
    public static Clip backShip;
    public static Clip death;
    public static Clip explosion;
    public static Clip goldShield;
    public static Clip hit;
    public static Clip item;
    public static Clip itemX;
    public static Clip menuClic;
    public static Clip menuMove;
    public static Clip powerDown;
    public static Clip powerGold;
    public static Clip powerUp;
    public static Clip shield;
    public static Clip shoot;
    public static Clip ultimatePower;
    public static Clip ultimateShield;
    public AudioInputStream inputbackShip;
    public AudioInputStream inputdeath;
    public AudioInputStream inputexplosion;
    public AudioInputStream inputgoldShield;
    public AudioInputStream inputhit;
    public AudioInputStream inputitem;
    public AudioInputStream inputitemX;
    public AudioInputStream inputmenuClic;
    public AudioInputStream inputmenuMove;
    public AudioInputStream inputpowerDown;
    public AudioInputStream inputpowerGold;
    public AudioInputStream inputpowerUp;
    public AudioInputStream inputshield;
    public AudioInputStream inputshoot;
    public AudioInputStream inputultimatePower;
    public AudioInputStream inputultimateShield;
    
    public void load() {
        try {
            this.inputbackShip = AudioSystem.getAudioInputStream(this.getClass().getResource("/song/backShip.wav"));
            (PlaySound.backShip = AudioSystem.getClip()).open(this.inputbackShip);
            this.inputdeath = AudioSystem.getAudioInputStream(this.getClass().getResource("/song/death.wav"));
            (PlaySound.death = AudioSystem.getClip()).open(this.inputdeath);
            this.inputexplosion = AudioSystem.getAudioInputStream(this.getClass().getResource("/song/explosion.wav"));
            (PlaySound.explosion = AudioSystem.getClip()).open(this.inputexplosion);
            this.inputgoldShield = AudioSystem.getAudioInputStream(this.getClass().getResource("/song/goldShield.wav"));
            (PlaySound.goldShield = AudioSystem.getClip()).open(this.inputgoldShield);
            this.inputhit = AudioSystem.getAudioInputStream(this.getClass().getResource("/song/hit.wav"));
            (PlaySound.hit = AudioSystem.getClip()).open(this.inputhit);
            this.inputitem = AudioSystem.getAudioInputStream(this.getClass().getResource("/song/item.wav"));
            (PlaySound.item = AudioSystem.getClip()).open(this.inputitem);
            this.inputitemX = AudioSystem.getAudioInputStream(this.getClass().getResource("/song/itemX.wav"));
            (PlaySound.itemX = AudioSystem.getClip()).open(this.inputitemX);
            this.inputmenuClic = AudioSystem.getAudioInputStream(this.getClass().getResource("/song/menuClic.wav"));
            (PlaySound.menuClic = AudioSystem.getClip()).open(this.inputmenuClic);
            this.inputmenuMove = AudioSystem.getAudioInputStream(this.getClass().getResource("/song/menuMove.wav"));
            (PlaySound.menuMove = AudioSystem.getClip()).open(this.inputmenuMove);
            this.inputpowerDown = AudioSystem.getAudioInputStream(this.getClass().getResource("/song/powerDown.wav"));
            (PlaySound.powerDown = AudioSystem.getClip()).open(this.inputpowerDown);
            this.inputpowerGold = AudioSystem.getAudioInputStream(this.getClass().getResource("/song/powerGold.wav"));
            (PlaySound.powerGold = AudioSystem.getClip()).open(this.inputpowerGold);
            this.inputpowerUp = AudioSystem.getAudioInputStream(this.getClass().getResource("/song/powerUp.wav"));
            (PlaySound.powerUp = AudioSystem.getClip()).open(this.inputpowerUp);
            this.inputshield = AudioSystem.getAudioInputStream(this.getClass().getResource("/song/shield.wav"));
            (PlaySound.shield = AudioSystem.getClip()).open(this.inputshield);
            this.inputshoot = AudioSystem.getAudioInputStream(this.getClass().getResource("/song/shoot.wav"));
            (PlaySound.shoot = AudioSystem.getClip()).open(this.inputshoot);
            this.inputultimatePower = AudioSystem.getAudioInputStream(this.getClass().getResource("/song/ultimatePower.wav"));
            (PlaySound.ultimatePower = AudioSystem.getClip()).open(this.inputultimatePower);
            this.inputultimateShield = AudioSystem.getAudioInputStream(this.getClass().getResource("/song/ultimateShield.wav"));
            (PlaySound.ultimateShield = AudioSystem.getClip()).open(this.inputultimateShield);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void play(final Clip clip) {
        try {
            clip.setFramePosition(0);
            clip.start();
        }
        catch (Exception ex) {}
    }
}
