/*
 * @test
 * @summary JLS 11.2.2: a try statement can throw an exception class E that a
 *          catch block can throw, that a finally block can throw, or that a
 *          resource initializer or the implicit close() of a
 *          try-with-resources statement can throw.
 * @compile/fail/ref=TryStatementThrowsChecked.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TryStatementThrowsChecked.java
 */

import java.io.IOException;

class TryStatementThrowsChecked {
    void m() {
        try {
        } finally {
            throw new Exception();   // error: unreported Exception thrown by finally
        }
    }

    void n() {
        try {
            f();
        } catch (IOException e) {
            throw new CloneNotSupportedException();   // error: unreported exception thrown by catch block
        }
    }

    void p() {
        try (Res r = open()) {   // error: unreported IOException thrown by resource initializer
        }
    }

    void q() {
        try (ClosingRes r = openClosing()) {   // error: unreported IOException thrown by close()
        }
    }

    static class Res implements AutoCloseable {
        public void close() {}
    }

    static class ClosingRes implements AutoCloseable {
        public void close() throws IOException {}
    }

    Res open() throws IOException { return new Res(); }
    ClosingRes openClosing() { return new ClosingRes(); }
    void f() throws IOException {}
}
