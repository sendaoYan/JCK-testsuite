/*
 * @test
 * @summary JLS 11.2.2: precise rethrow - the exception classes excluded by a
 *          catch clause to the left are not rethrown, but every other checked
 *          exception class the try block can throw must still be declared.
 * @compile/fail/ref=ThrowStatementExactTypeUnreported.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ThrowStatementExactTypeUnreported.java
 */

import java.io.FileNotFoundException;
import java.io.IOException;

class ThrowStatementExactTypeUnreported {
    void m() throws IOException {
        try {
            if (System.nanoTime() < 0) throw new FileNotFoundException();
            if (System.nanoTime() > 0) throw new CloneNotSupportedException();
        } catch (IOException e) {
            // catches FileNotFoundException
        } catch (Exception e) {
            throw e;   // error: CloneNotSupportedException is not declared
        }
    }

    void n() throws CloneNotSupportedException {
        try {
            if (System.nanoTime() < 0) throw new FileNotFoundException();
            if (System.nanoTime() > 0) throw new CloneNotSupportedException();
        } catch (Exception e) {
            throw e;   // error: without the left catch, FileNotFoundException is not excluded
        }
    }
}
