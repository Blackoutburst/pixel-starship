package android.content.res;

import java.util.ArrayList;
import java.util.List;

/** Android stand-in: a resource id is the position of the drawable's name in a list. */
public class Resources {
    private static final int FIRST_ID = 1;
    private static final List<String> NAMES = new ArrayList<>();

    public int getIdentifier(String name, String type, String packageName) {
        int index = NAMES.indexOf(name);
        if (index < 0) {
            index = NAMES.size();
            NAMES.add(name);
        }
        return FIRST_ID + index;
    }

    public static String nameOf(int id) {
        return NAMES.get(id - FIRST_ID);
    }

    /** Every drawable the game has asked for so far, so the page can load them before the game starts. */
    public static String[] requestedNames() {
        return NAMES.toArray(new String[0]);
    }
}
