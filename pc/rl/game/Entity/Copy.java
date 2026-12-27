package Entity;

import java.io.IOException;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import sun.misc.Unsafe;

/**
 * Copies the whole game, to try several ways from one moment. Only for examining deaths ({@link pcrl.Deaths}); no bot plays with it. The legacy game keeps
 * everything in static fields, so a copy is all static fields of its classes and everything that hangs on them, plus the watching done by RlGame.
 */
public final class Copy {
    private static final Unsafe U = unsafe();

    /** One field: where it is, and its type. */
    private record Place(Object base, long offset, Class<?> type) {
    }

    private final RlGame game;
    private final List<Place> places = new ArrayList<>();
    private final Map<Class<?>, Place[]> fields = new HashMap<>();
    private IdentityHashMap<Object, Object> made;
    /** Not 0: every random generator copied gets a new seed made from this. */
    private long seed;

    public Copy(RlGame game) {
        this.game = game;
        Path root = Path.of(System_property("pc.game"));
        try (Stream<Path> files = Files.walk(root)) {
            for (Path file : files.filter(f -> f.toString().endsWith(".class")).sorted().toList()) {
                String name = root.relativize(file).toString().replace('/', '.').replaceAll("\\.class$", "");
                if (!name.matches("(Entity|Projectiles|Effects|Game|pc|org\\.lwjgl\\.input)\\..*") || name.startsWith("Entity.Copy") || name.startsWith("Entity.RlGame$")) {
                    continue;
                }
                for (Field f : Class.forName(name, true, getClass().getClassLoader()).getDeclaredFields()) {
                    if (!Modifier.isStatic(f.getModifiers()) || f.isSynthetic()) {
                        continue;
                    }
                    if (!Modifier.isFinal(f.getModifiers())) {
                        places.add(new Place(U.staticFieldBase(f), U.staticFieldOffset(f), f.getType()));
                    } else if (!f.getType().isPrimitive() && f.getType() != String.class && !f.getType().isArray()) {
                        // A final field cannot be put back. None of these may hold anything that changes.
                        System_err("not copied, final: " + f);
                    }
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException(e);
        }
        for (Place p : of(RlGame.class)) {
            places.add(new Place(game, p.offset, p.type));
        }
    }

    // The package has its own class System.
    private static String System_property(String name) {
        return java.lang.System.getProperty(name);
    }

    private static void System_err(String text) {
        java.lang.System.err.println(text);
    }

    /** The game as it is now. The game must be put back with {@link #load} before it goes on, or this copy changes with it. */
    public Object[] save() {
        Object[] all = new Object[places.size()];
        for (int i = 0; i < all.length; i++) {
            Place p = places.get(i);
            all[i] = p.type.isPrimitive() ? (Object) bits(p.type, p.base, p.offset) : U.getObject(p.base, p.offset);
        }
        return all;
    }

    /** Puts a fresh copy of the saved game in place; it can be loaded any number of times. */
    public void load(Object[] saved) {
        made = new IdentityHashMap<>(4096);
        for (int i = 0; i < saved.length; i++) {
            Place p = places.get(i);
            if (p.type.isPrimitive()) {
                put(p.type, p.base, p.offset, (Long) saved[i]);
            } else {
                U.putObject(p.base, p.offset, p.base == game && saved[i] != null ? cloned(saved[i]) : copy(saved[i]));
            }
        }
        made = null;
    }

    /** The same, but every random generator goes on with other numbers. */
    public void loadOther(Object[] saved, long salt) {
        seed = salt * 0x9E3779B97F4A7C15L | 1;
        load(saved);
        seed = 0;
    }

    /**
     * The same, but without what a player cannot know: things that have not come into the picture yet are put far away, and every random generator goes
     * on with other numbers than in the real game.
     */
    public void loadSeen(Object[] saved, long salt) {
        seed = salt * 0x9E3779B97F4A7C15L | 1;
        load(saved);
        seed = 0;
        float edge = -Game.Camera.scrollX + pcrl.Screen.WIDTH;
        for (List<Entity> list : List.of(EntityManager.asteroids, EntityManager.Enemy, EntityManager.Items)) {
            for (int i = 0; i < list.size(); i++) {
                if (list.get(i).x >= edge) {
                    list.get(i).x += 100000;
                }
            }
        }
    }

    /** The arrays RlGame watches with. */
    private static Object cloned(Object array) {
        int n = Array.getLength(array);
        Object to = Array.newInstance(array.getClass().getComponentType(), n);
        java.lang.System.arraycopy(array, 0, to, 0, n);
        return to;
    }

    private Object copy(Object from) {
        if (from == null || from instanceof String || from instanceof Field || from instanceof float[]
                || from instanceof Game.PlaySound || from instanceof Game.PlaySong || from.getClass().getName().startsWith("org.")) {
            return from; // float[]: the colours, which never change; the sounds hold nothing
        }
        Object to = made.get(from);
        if (to != null) {
            return to;
        }
        Class<?> type = from.getClass();
        try {
            if (from instanceof Object[] old) {
                Object[] all = (Object[]) Array.newInstance(type.getComponentType(), old.length);
                made.put(from, all);
                for (int i = 0; i < all.length; i++) {
                    all[i] = copy(old[i]);
                }
                return all;
            }
            if (type.isArray() || type.getName().startsWith("java.") && type != ArrayList.class) {
                throw new IllegalStateException("cannot copy " + type);
            }
            to = U.allocateInstance(type);
        } catch (InstantiationException e) {
            throw new IllegalStateException(e);
        }
        made.put(from, to);
        for (Place p : of(type)) {
            if (p.type.isPrimitive()) {
                put(p.type, to, p.offset, bits(p.type, from, p.offset));
            } else {
                U.putObject(to, p.offset, copy(U.getObject(from, p.offset)));
            }
        }
        if (seed != 0 && to instanceof Random random) {
            seed += 0x9E3779B97F4A7C15L;
            random.setSeed(seed ^ (seed >>> 29));
        }
        return to;
    }

    /** The fields of an object, with those of the classes above it. */
    private Place[] of(Class<?> type) {
        return fields.computeIfAbsent(type, t -> {
            List<Place> all = new ArrayList<>();
            for (Class<?> c = t; c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (!Modifier.isStatic(f.getModifiers())) {
                        all.add(new Place(null, U.objectFieldOffset(f), f.getType()));
                    }
                }
            }
            return all.toArray(new Place[0]);
        });
    }

    private static long bits(Class<?> type, Object base, long offset) {
        if (type == float.class || type == int.class) {
            return U.getInt(base, offset);
        } else if (type == boolean.class) {
            return U.getBoolean(base, offset) ? 1 : 0;
        } else if (type == long.class || type == double.class) {
            return U.getLong(base, offset);
        }
        throw new IllegalStateException("type " + type);
    }

    private static void put(Class<?> type, Object base, long offset, long value) {
        if (type == float.class || type == int.class) {
            U.putInt(base, offset, (int) value);
        } else if (type == boolean.class) {
            U.putBoolean(base, offset, value != 0);
        } else {
            U.putLong(base, offset, value);
        }
    }

    private static Unsafe unsafe() {
        try {
            Field f = Unsafe.class.getDeclaredField("theUnsafe");
            f.setAccessible(true);
            return (Unsafe) f.get(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
