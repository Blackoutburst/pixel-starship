package Game;

/** Takes the place of LWJGL's Keyboard in the legacy package Game. */
final class Keyboard {
    private Keyboard() {
    }

    static boolean isKeyDown(int key) {
        return ref.Original.isKeyDown(key);
    }
}
