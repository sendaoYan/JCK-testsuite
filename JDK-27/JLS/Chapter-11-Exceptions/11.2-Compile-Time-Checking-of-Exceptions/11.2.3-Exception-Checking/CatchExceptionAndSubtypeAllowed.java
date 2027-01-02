/*
 * @test
 * @summary JLS 11.2.3: a catch clause that can catch Exception or a superclass
 *          of Exception is always legal; and a catch clause may catch a subtype
 *          of a checked exception class that the try block can throw
 *          (Example 11.2.3-1, third form).
 * @compile CatchExceptionAndSubtypeAllowed.java
 */

import java.io.FileNotFoundException;
import java.io.IOException;

class CatchExceptionAndSubtypeAllowed {
    void catchException() {
        try {
            int x = 1;
        } catch (Exception e) {
        }
    }

    void catchThrowable() {
        try {
            int x = 1;
        } catch (Throwable t) {
        }
    }

    void catchSubtype() throws IOException {
        try {
            m();
        } catch (FileNotFoundException fnfe) {
        }
    }

    void m() throws IOException {
        throw new FileNotFoundException();
    }
}
