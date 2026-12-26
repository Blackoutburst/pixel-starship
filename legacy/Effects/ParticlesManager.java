package Effects;

import java.util.*;
import Game.*;
import org.lwjgl.opengl.*;

public class ParticlesManager
{
    public static List<Particles> particles;
    
    static {
        ParticlesManager.particles = new ArrayList<Particles>();
    }
    
    public static void update() {
        for (final Particles p : ParticlesManager.particles) {
            p.update();
        }
        try {
            for (final Particles p : ParticlesManager.particles) {
                if (p.remove) {
                    ParticlesManager.particles.remove(p);
                }
            }
        }
        catch (Exception ex) {}
    }
    
    public static void render() {
        for (final Particles p : ParticlesManager.particles) {
            if (p.x + p.w > -Camera.scrollX && p.x < -Camera.scrollX + Display.getWidth() && p.y + p.h > 0.0f && p.y < Display.getHeight()) {
                p.render();
            }
        }
    }
    
    public static void add(final Particles p) {
        ParticlesManager.particles.add(p);
    }
}
