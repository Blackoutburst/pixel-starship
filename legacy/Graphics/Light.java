package Graphics;

import org.lwjgl.util.vector.*;
import Game.*;
import org.lwjgl.opengl.*;

public class Light
{
    public Vector2f location;
    public float red;
    public float green;
    public float blue;
    public boolean remove;
    
    public Light(final Vector2f location, final float red, final float green, final float blue, final boolean remove) {
        this.location = location;
        this.red = red;
        this.green = green;
        this.blue = blue;
        this.remove = remove;
    }
    
    public Vector2f getLocation() {
        return this.location;
    }
    
    public void setLocation(final Vector2f location) {
        this.location = location;
    }
    
    public void update() {
        final Vector2f location = this.location;
        location.x += 60.0f;
        if (this.location.x > -Camera.scrollX + Display.getWidth()) {
            this.remove = true;
        }
        if (this.location.x < -Camera.scrollX) {
            this.remove = true;
        }
        if (this.location.y < 0.0f) {
            this.remove = true;
        }
        if (this.location.y > Display.getHeight()) {
            this.remove = true;
        }
    }
}
