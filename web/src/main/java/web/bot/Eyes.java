package web.bot;

import org.teavm.jso.JSObject;

/**
 * Takes in what is on the screen, in the game's 1920x1080 pixels with (0, 0) at the top left. Speeds are in pixels per
 * frame over the screen. Nothing outside the screen may be used: bot/js/world.js leaves that out.
 */
public interface Eyes extends JSObject {
    void ship(double x, double y, int shield, double speed);

    /** An asteroid, or an enemy shot. */
    void hazard(double x, double y, double width, double height, double speedX, double speedY, boolean shot);

    /** @param type 0 to 3 */
    void enemy(double x, double y, int type);

    void pickup(double x, double y, double width, double height);
}
