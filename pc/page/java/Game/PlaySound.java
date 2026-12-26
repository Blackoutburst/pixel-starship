package Game;

import pc.page.Canvas;

/** Takes the place of legacy/Game/PlaySound.java: tells the page which sound effect to play. The numbers are the places in SOUNDS of sound.js. */
public class PlaySound {
    public static final Sound backShip = new Sound(0);
    public static final Sound death = new Sound(1);
    public static final Sound explosion = new Sound(2);
    public static final Sound goldShield = new Sound(3);
    public static final Sound hit = new Sound(4);
    public static final Sound item = new Sound(5);
    public static final Sound itemX = new Sound(6);
    public static final Sound menuClic = new Sound(7);
    public static final Sound menuMove = new Sound(8);
    public static final Sound powerDown = new Sound(9);
    public static final Sound powerGold = new Sound(10);
    public static final Sound powerUp = new Sound(11);
    public static final Sound shield = new Sound(12);
    public static final Sound shoot = new Sound(13);
    public static final Sound ultimatePower = new Sound(14);
    public static final Sound ultimateShield = new Sound(15);

    public void play(Sound sound) {
        Canvas.sound(sound.number);
    }
}
