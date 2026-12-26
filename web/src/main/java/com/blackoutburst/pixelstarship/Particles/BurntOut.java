package com.blackoutburst.pixelstarship.Particles;

/**
 * Speed for the bot page. The original takes at most one burnt-out spark per frame out of its list, so in a long run
 * thousands of them stay in it. They are neither moved nor drawn any more, but going through them takes most of the time
 * of a frame. In this package because the field is protected.
 */
public final class BurntOut {
    private BurntOut() {
    }

    public static void remove() {
        ParticlesManager.particles.removeIf(spark -> spark.removed);
    }
}
