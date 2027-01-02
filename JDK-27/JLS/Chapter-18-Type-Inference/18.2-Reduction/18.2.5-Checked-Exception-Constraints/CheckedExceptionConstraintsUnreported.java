/*
 * @test
 * @summary JLS 18.2.5: when a lambda passed to a generic method declares a
 *          checked exception, it must be a subtype of the throws type variable
 *          inferred for the invocation; an unrelated checked exception in the
 *          caller's throws clause does not cover it.
 * @compile/fail/ref=CheckedExceptionConstraintsUnreported.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US CheckedExceptionConstraintsUnreported.java
 */

import java.io.IOException;

class CheckedExceptionConstraintsUnreported {
    interface Th<X extends Exception> { void run() throws X; }

    static <X extends Exception> void m(Th<X> t) throws X { t.run(); }

    static void caller() throws ClassNotFoundException {
        m(() -> { throw new IOException(); });
    }
}
