package web.bot;

import java.util.Random;

/**
 * EntityManager and ParticlesManager each keep one Random for as long as the page is open. For a run that can be repeated
 * they have to start again with it, but both are private. {@link web.build.BotCalls} gives the two classes these instead.
 */
public class StaticRandom extends Random {
    /** What a freshly opened page does: new Random() takes its seed from Math.random in this way. */
    private void start() {
        setSeed((long) (Math.random() * 2.81474976710656E14 - 1.0));
    }

    public static final class OfEntities extends StaticRandom {
        private static OfEntities instance;

        public OfEntities() {
            instance = this;
        }

        public static void renew() {
            ((StaticRandom) instance).start();
        }
    }

    public static final class OfParticles extends StaticRandom {
        private static OfParticles instance;

        public OfParticles() {
            instance = this;
        }

        public static void renew() {
            ((StaticRandom) instance).start();
        }
    }
}
