package Entity;

import pc.Clock;

/** Takes the place of java.lang.System in the legacy package Entity (same trick as {@link Random}): the clock of the simulation. */
final class System {
    private System() {
    }

    static long nanoTime() {
        return Clock.nanos;
    }

    static void exit(int code) {
        throw new IllegalStateException("The game wants to close");
    }
}
