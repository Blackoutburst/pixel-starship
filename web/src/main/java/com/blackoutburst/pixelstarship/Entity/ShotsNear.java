package com.blackoutburst.pixelstarship.Entity;

import com.blackoutburst.pixelstarship.Game.GameCore;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Speed for the bot page. The original compares every enemy ship with every shot of the player. Late in a run there are
 * hundreds of ships, nearly all far beyond the right edge of the screen, where shots are taken away. Those need no look.
 * In this package because the field is protected. {@link web.build.BotCalls} sends the calls of the four enemies here.
 */
public final class ShotsNear {
    private ShotsNear() {
    }

    /** @param shots all the player's shots, which this enemy asks for */
    public static Iterator iterator(List shots, Entity enemy) {
        // More than the length of a shot beyond the edge, as in training (EntityView.shotsNear there).
        return enemy.x > GameCore.xCamera + GameCore.screenW + 300 ? Collections.emptyIterator() : shots.iterator();
    }
}
