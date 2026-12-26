package Entity;

import java.lang.reflect.Field;

/** EntityManager's private count of the waves of enemies added so far. The game never sets it back, see README. */
public final class MoreShips {
    private static Field field;

    private MoreShips() {
    }

    private static Field field() throws ReflectiveOperationException {
        if (field == null) {
            field = EntityManager.class.getDeclaredField("addMoreShip");
            field.setAccessible(true);
        }
        return field;
    }

    public static void reset() {
        try {
            field().setInt(null, 0);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    public static int count() {
        try {
            return field().getInt(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
