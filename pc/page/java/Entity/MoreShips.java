package Entity;

import java.lang.reflect.Field;

/** The same as sim/Entity/MoreShips.java, with the two calls that older TeaVM versions know (see pom.xml for why an older one). */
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
            field().set(null, 0);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    public static int count() {
        try {
            return (Integer) field().get(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
