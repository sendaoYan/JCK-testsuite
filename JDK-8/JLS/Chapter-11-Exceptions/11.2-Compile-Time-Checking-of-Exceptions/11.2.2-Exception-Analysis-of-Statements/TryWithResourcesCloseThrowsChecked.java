/*
 * @test
 * @summary JLS 11.2.2 (Java SE 8): a try-with-resources statement can throw the
 *          exception classes that the automatic invocation of close() can
 *          throw; the unreported IOException from Closeable.close is a
 *          compile-time error (unreported.exception.implicit.close).
 * @compile/fail/ref=TryWithResourcesCloseThrowsChecked.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TryWithResourcesCloseThrowsChecked.java
 */

import java.io.Closeable;

class TryWithResourcesCloseThrowsChecked {
    void m() {
        try (Closeable c = open()) { }   // error: close() throws IOException
    }

    Closeable open() { return null; }
}
