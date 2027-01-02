/*
 * @test
 * @summary JLS 11.2.2 (Java SE 8): a try-with-resources statement can throw
 *          the exception classes that an expression used to initialize a
 *          resource can throw.
 * @compile/fail/ref=ResourceInitializerThrowsChecked.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ResourceInitializerThrowsChecked.java
 */

import java.io.IOException;

class ResourceInitializerThrowsChecked {
    static class Res implements AutoCloseable {
        public void close() {}   // close throws no checked exception
    }

    void m() {
        try (Res r = open()) { }   // error: unreported IOException from open()
    }

    Res open() throws IOException { return null; }
}
