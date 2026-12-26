package Game;

import Entity.*;
import org.lwjgl.opengl.*;
import Graphics.*;

public class Camera
{
    public static float scrollX;
    public static float speed;
    public static float x;
    public static float x2;
    
    static {
        Camera.speed = 0.0f;
    }
    
    public static void move() {
        if (EntityManager.Extra) {
            if (!EntityPlayer.dead) {
                if (!EntityManager.pause) {
                    if (Camera.speed < 4500.0f) {
                        ++Camera.speed;
                    }
                    Camera.scrollX -= 10.0f + Camera.speed / 500.0f;
                }
            }
            else {
                Camera.speed = 0.0f;
            }
        }
        else if (!EntityPlayer.dead) {
            if (!EntityManager.pause) {
                if (Camera.speed < 3000.0f) {
                    ++Camera.speed;
                }
                Camera.scrollX -= 10.0f + Camera.speed / 500.0f;
            }
        }
        else {
            Camera.speed = 0.0f;
        }
    }
    
    public static void background() {
        GL11.glTranslatef(Camera.scrollX, 0.0f, 0.0f);
        TextureLoader.background.bind();
        Quads.QuadS(0.0f + Camera.x, 0.0f, (float)Display.getWidth(), (float)Display.getHeight(), Colors.white, 0.0f);
        if (Camera.x + Display.getWidth() < -Camera.scrollX) {
            Camera.x += Display.getWidth() * 2;
        }
        Quads.QuadS(Display.getWidth() + Camera.x2, 0.0f, (float)Display.getWidth(), (float)Display.getHeight(), Colors.white, 0.0f);
        if (Camera.x2 + Display.getWidth() * 2 < -Camera.scrollX) {
            Camera.x2 += Display.getWidth() * 2;
        }
    }
}
