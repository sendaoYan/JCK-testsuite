/*
 * @test
 * @summary JLS 11.1.1: Throwable is a checked exception class (it is neither a
 *          subclass of RuntimeException nor of Error), so throwing it requires
 *          a throws clause or a handler.
 * @compile/fail/ref=ThrowableIsChecked.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ThrowableIsChecked.java
 */

class ThrowableIsChecked {
    void m() {
        throw new Throwable();   // error: unreported checked exception Throwable
    }
}
