package pc;

import org.lwjgl.input.Keyboard;

/** The keys a player can hold, one bit each. */
public final class Keys {
    public static final int UP = Keyboard.UP;
    public static final int DOWN = Keyboard.DOWN;
    public static final int LEFT = Keyboard.LEFT;
    public static final int RIGHT = Keyboard.RIGHT;
    /** Left shift: half speed. */
    public static final int SLOW = Keyboard.SLOW;
    /** Right shift. Holding it fires as often as the game allows. */
    public static final int FIRE = Keyboard.FIRE;
    /** R. Only does something after a death. */
    public static final int RESTART = Keyboard.RESTART;

    private Keys() {
    }
}
