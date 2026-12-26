package pcrl;

/**
 * What a player can see and remember, and nothing else. Every list holds only things that are at least partly inside the 1920x1080 picture, with two
 * small exceptions: shots and beams that have just left it stay for at most one frame, until the game removes them, and a beam just fired is given at
 * the left edge, where it flies from, although the game draws it at the gun in that picture (see RlGame.look).
 *
 * <p>Positions are on the screen, speeds per frame. The speed of a rock, a shot or a beam is taken from the game as soon as the thing is there. A player
 * needs two pictures for that, so in the first frame of a thing the bot knows a little more than a player.
 */
public final class Screen {
    public static final int WIDTH = 1920;
    public static final int HEIGHT = 1080;
    /** This enemy has not fired since it came into the picture, so nothing is known about its rhythm; for the crosshair: it is not there. */
    public static final int UNKNOWN = -1;

    // The ship and the numbers written on the screen.
    public float x;
    public float y;
    public int shield;
    public int power;
    public int score;
    /** Frames since the start. A player has a clock; the flight is the same in every run, so it also gives the distance and the speed. */
    public int time;
    /** Distance flown and pixels per frame, both a function of the time alone. */
    public float distance;
    public float camera;

    public int rocks;
    public final float[] rockX = new float[80];
    public final float[] rockY = new float[80];
    public final float[] rockSize = new float[80];
    public final float[] rockVx = new float[80];
    public final float[] rockVy = new float[80];
    /** Hits left: the size gives the hits at the start, the picture shows the damage. */
    public final int[] rockHits = new int[80];

    public int enemies;
    /** 1 machine gun, 2 shotgun, 3 sniper, as in Peek. */
    public final int[] enemyKind = new int[300];
    public final float[] enemyX = new float[300];
    public final float[] enemyY = new float[300];
    /** -1 up, 1 down, 0 not seen moving yet. */
    public final int[] enemyDirection = new int[300];
    public final int[] enemyHits = new int[300];
    /** Frames since its last shot that ended a round (its timer began again then), or UNKNOWN while it slides in. */
    public final int[] enemySince = new int[300];
    /** Sniper only: shots of the present burst seen so far. */
    public final int[] enemyBurst = new int[300];

    public int items;
    /** Kinds as in Peek: 4 power, 5 gold power, 6 ultimate power, 7 shield, 8 gold shield, 9 ultimate shield, 10 point, 11 blue point, 12 power down. */
    public final int[] itemKind = new int[24];
    public final float[] itemX = new float[24];
    public final float[] itemY = new float[24];
    public final float[] itemSize = new float[24];

    public int bullets;
    public final float[] bulletX = new float[1500];
    public final float[] bulletY = new float[1500];
    /** Own movement; the flight of the camera comes on top. */
    public final float[] bulletVx = new float[1500];
    public final float[] bulletVy = new float[1500];

    public int beams;
    public final float[] beamX = new float[100];
    public final float[] beamY = new float[100];
    public final float[] beamVx = new float[100];
    public final float[] beamVy = new float[100];

    /** The ship's own shots. */
    public int shots;
    public final float[] shotX = new float[400];
    public final float[] shotY = new float[400];
    public final float[] shotVx = new float[400];
    public final float[] shotVy = new float[400];

    /** The giant ship's crosshair: follows the ship, or stands still, and since how many frames. UNKNOWN: not there. */
    public int aiming;
    public int locked;
    public float crossX;
    public float crossY;
}
