package android.content;

import android.content.res.Resources;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import web.Platform;

/** Android stand-in. The game's private files are kept in the browser's local storage. */
public class Context {
    private final Resources resources = new Resources();

    public Resources getResources() {
        return resources;
    }

    public String getPackageName() {
        return "";
    }

    public Context getApplicationContext() {
        return this;
    }

    public FileInputStream openFileInput(String name) throws FileNotFoundException {
        String saved = Platform.get().readFile(name);
        if (saved == null) {
            throw new FileNotFoundException(name);
        }
        // TeaVM keeps files in memory only: put the saved text there, then open it as usual.
        try (FileOutputStream out = new FileOutputStream(name)) {
            out.write(saved.getBytes());
        } catch (IOException e) {
            throw new FileNotFoundException(name);
        }
        return new FileInputStream(name);
    }

    public FileOutputStream openFileOutput(String name, int mode) throws FileNotFoundException {
        return new SavedFile(name);
    }

    private static final class SavedFile extends FileOutputStream {
        private final String name;
        private final ByteArrayOutputStream content = new ByteArrayOutputStream();

        SavedFile(String name) throws FileNotFoundException {
            super(name);
            this.name = name;
        }

        @Override
        public void write(byte[] bytes) throws IOException {
            content.write(bytes);
        }

        @Override
        public void close() throws IOException {
            super.close();
            Platform.get().writeFile(name, content.toString());
        }
    }
}
