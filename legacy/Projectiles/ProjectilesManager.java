package Projectiles;

import Entity.*;
import java.util.*;
import Game.*;
import org.lwjgl.opengl.*;

public class ProjectilesManager
{
    public static List<Projectile> projectiles;
    public static List<Projectile> projectilesIA;
    public static List<Projectile> Eprojectiles;
    public static List<Projectile> BSprojectiles;
    
    static {
        ProjectilesManager.projectiles = new ArrayList<Projectile>();
        ProjectilesManager.projectilesIA = new ArrayList<Projectile>();
        ProjectilesManager.Eprojectiles = new ArrayList<Projectile>();
        ProjectilesManager.BSprojectiles = new ArrayList<Projectile>();
    }
    
    public static void update() {
        for (final Projectile p : ProjectilesManager.projectiles) {
            if (!p.remove && !EntityManager.pause) {
                p.update();
            }
        }
        try {
            for (final Projectile p : ProjectilesManager.projectiles) {
                if (p.remove) {
                    ProjectilesManager.projectiles.remove(p);
                }
            }
        }
        catch (Exception ex) {}
        for (final Projectile p : ProjectilesManager.projectilesIA) {
            if (!p.remove && !EntityManager.pause) {
                p.update();
            }
        }
        try {
            for (final Projectile p : ProjectilesManager.projectilesIA) {
                if (p.remove) {
                    ProjectilesManager.projectilesIA.remove(p);
                }
            }
        }
        catch (Exception ex2) {}
        for (final Projectile p : ProjectilesManager.Eprojectiles) {
            if (!p.remove && !EntityManager.pause) {
                p.update();
            }
        }
        try {
            for (final Projectile p : ProjectilesManager.Eprojectiles) {
                if (p.remove) {
                    ProjectilesManager.Eprojectiles.remove(p);
                }
            }
        }
        catch (Exception ex3) {}
        for (final Projectile p : ProjectilesManager.BSprojectiles) {
            if (!p.remove && !EntityManager.pause) {
                p.update();
            }
        }
        try {
            for (final Projectile p : ProjectilesManager.BSprojectiles) {
                if (p.remove) {
                    ProjectilesManager.BSprojectiles.remove(p);
                }
            }
        }
        catch (Exception ex4) {}
    }
    
    public static void render() {
        for (final Projectile p : ProjectilesManager.projectiles) {
            if (!p.remove && p.x + p.w > -Camera.scrollX && p.x < -Camera.scrollX + Display.getWidth() && p.y + p.h > 0.0f && p.y < Display.getHeight()) {
                p.render();
            }
        }
        for (final Projectile p : ProjectilesManager.projectilesIA) {
            if (!p.remove && p.x + p.w > -Camera.scrollX && p.x < -Camera.scrollX + Display.getWidth() && p.y + p.h > 0.0f && p.y < Display.getHeight()) {
                p.render();
            }
        }
        for (final Projectile p : ProjectilesManager.Eprojectiles) {
            if (!p.remove && p.x + p.w > -Camera.scrollX && p.x < -Camera.scrollX + Display.getWidth() && p.y + p.h > 0.0f && p.y < Display.getHeight()) {
                p.render();
            }
        }
        for (final Projectile p : ProjectilesManager.BSprojectiles) {
            if (!p.remove && p.x + p.w > -Camera.scrollX && p.x < -Camera.scrollX + Display.getWidth() && p.y + p.h > 0.0f && p.y < Display.getHeight()) {
                p.render();
            }
        }
    }
    
    public static void light() {
        for (final Projectile p : ProjectilesManager.projectiles) {
            if (!p.remove && p.x + p.w > -Camera.scrollX && p.x < -Camera.scrollX + Display.getWidth() && p.y + p.h > 0.0f && p.y < Display.getHeight()) {
                p.light();
            }
        }
        for (final Projectile p : ProjectilesManager.projectilesIA) {
            if (!p.remove && p.x + p.w > -Camera.scrollX && p.x < -Camera.scrollX + Display.getWidth() && p.y + p.h > 0.0f && p.y < Display.getHeight()) {
                p.light();
            }
        }
        for (final Projectile p : ProjectilesManager.Eprojectiles) {
            if (!p.remove && p.x + p.w > -Camera.scrollX && p.x < -Camera.scrollX + Display.getWidth() && p.y + p.h > 0.0f && p.y < Display.getHeight()) {
                p.light();
            }
        }
        for (final Projectile p : ProjectilesManager.BSprojectiles) {
            if (!p.remove && p.x + p.w > -Camera.scrollX && p.x < -Camera.scrollX + Display.getWidth() && p.y + p.h > 0.0f && p.y < Display.getHeight()) {
                p.light();
            }
        }
    }
}
