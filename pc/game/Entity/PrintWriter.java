package Entity;

import java.io.FileNotFoundException;
import java.io.UnsupportedEncodingException;

/** Takes the place of java.io.PrintWriter in the legacy package Entity: the high score file is not written. */
final class PrintWriter {
    PrintWriter(String file, String charset) throws FileNotFoundException, UnsupportedEncodingException {
    }

    void println(Object value) {
    }

    void close() {
    }
}
