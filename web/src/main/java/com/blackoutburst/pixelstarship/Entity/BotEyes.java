package com.blackoutburst.pixelstarship.Entity;

import com.blackoutburst.pixelstarship.Game.GameCore;
import web.bot.Eyes;

/**
 * Reads the ships, asteroids and the shield pickup for the bot page. In this package because the fields are protected.
 * Only reads. The numbers are the same as in training (EntityView.look there).
 */
public final class BotEyes {
    private BotEyes() {
    }

    private static EntityPlayer ship() {
        return (EntityPlayer) EntityManager.player.get(0);
    }

    public static int shield() {
        return ship().shield;
    }

    public static boolean dying() {
        return ship().dead;
    }

    /** What an earlier run may have left behind. */
    public static void forgetRun() {
        EntityPlayer.hit = false;
        EntityPlayer.rDeath = false;
        EntityPlayer.gamecoin = 0;
        EntityPlayer.gamecrystal = 0;
    }

    /** @param shipCamera where the camera was when the ship was last moved */
    public static void look(Eyes eyes, double shipCamera) {
        double camera = GameCore.xCamera;
        EntityPlayer ship = ship();
        eyes.ship(ship.x - shipCamera, ship.y, ship.shield, GameCore.speed);
        for (Entity a : EntityManager.asteroid) {
            eyes.hazard(a.x - camera, a.y, a.width, a.height, a.xa - (double) GameCore.speed, a.ya, false);
        }
        for (Entity e : EntityManager.ship) {
            eyes.enemy(e.x - camera, e.y,
                    e instanceof EntityBot1 ? 0 : e instanceof EntityBot2 ? 1 : e instanceof EntityBot3 ? 2 : 3);
        }
        for (Entity item : EntityManager.item) {
            eyes.pickup(item.x - camera, item.y, item.width, item.height);
        }
    }
}
