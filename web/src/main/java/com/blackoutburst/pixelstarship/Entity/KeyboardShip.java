package com.blackoutburst.pixelstarship.Entity;

import com.blackoutburst.pixelstarship.Game.GameCore;

/**
 * Moves the ship with the keyboard like Blackout's PC version: one fixed speed per axis, no acceleration, both axes
 * added separately (so diagonals are faster), half speed with left Shift, stopped by the screen edges.
 *
 * The recovered EntityPlayer only knows dragging. While a finger moves (event type 2) it puts the ship at
 * "touch position + xpos/ypos". This class uses exactly that: for one frame it says "a finger moved" and picks
 * xpos/ypos so that the ship lands where the keys want it. A real drag then goes on from there, without a jump.
 *
 * It lives in this package because xpos and ypos are only visible here.
 */
public class KeyboardShip {
    /**
     * Speed on each axis in screen heights per second. The PC version moved 10 pixels per frame; on a 1080 pixel high
     * screen at 60 frames per second (the 60 is an assumption) that is 600 pixels per second.
     */
    public static final float SPEED = 600.0f / 1080.0f;
    /** Left Shift: 5 instead of 10 pixels per frame. */
    public static final float SLOW = 0.5f;

    private static final float FRAMES_PER_SECOND = 60.0f;
    private static final float MOVE = 2.0f;

    /** The ship this was following; every run has a new one. */
    private EntityPlayer ship;
    /** Where the ship is on the screen. EntityPlayer keeps this in a private field. */
    private float shipX;

    private boolean eventTypeChanged;
    private float eventType;

    public void beforeFrame(int right, int down, boolean slow) {
        EntityPlayer player = player();
        if (player == null || player.dead || GameCore.pause) {
            return;
        }
        if (player != ship) {
            ship = player;
            shipX = GameCore.screenW / 2; // where EntityPlayer starts
        }
        boolean dragging = GameCore.eventType == MOVE;
        float x = clamp(dragging ? GameCore.xTouch + player.xpos : shipX, GameCore.screenW - player.width);
        if (right != 0 || down != 0) {
            float step = SPEED * GameCore.screenH / FRAMES_PER_SECOND * (slow ? SLOW : 1.0f);
            float y = clamp(dragging ? GameCore.yTouch + player.ypos : player.y, GameCore.screenH - player.height);
            x = clamp(x + right * step, GameCore.screenW - player.width);
            y = clamp(y + down * step, GameCore.screenH - player.height);
            player.xpos = x - GameCore.xTouch;
            player.ypos = y - GameCore.yTouch;
            eventTypeChanged = true;
            eventType = GameCore.eventType;
            GameCore.eventType = MOVE;
        }
        shipX = x;
    }

    public void afterFrame() {
        if (eventTypeChanged) {
            eventTypeChanged = false;
            GameCore.eventType = eventType;
        }
    }

    private static float clamp(float value, float max) {
        return Math.max(0.0f, Math.min(max, value));
    }

    private static EntityPlayer player() {
        return EntityManager.player.isEmpty() ? null : (EntityPlayer) EntityManager.player.get(0);
    }

    /** Position and shield of the ship as JSON, for the tests. */
    public String state() {
        EntityPlayer player = player();
        if (player == null) {
            return "null";
        }
        return "{\"x\":" + shipX + ",\"y\":" + player.y + ",\"width\":" + player.width + ",\"height\":" + player.height
                + ",\"shield\":" + player.shield + "}";
    }
}
