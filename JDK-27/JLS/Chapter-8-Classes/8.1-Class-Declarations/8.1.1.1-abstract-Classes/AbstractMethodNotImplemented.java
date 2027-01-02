/*
 * @test
 * @summary JLS 8.1.1.1 / 8.4.3.1: every subclass of an abstract class that is
 *          not itself abstract must provide an implementation for each abstract
 *          method, or a compile-time error occurs.
 * @compile/fail/ref=AbstractMethodNotImplemented.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AbstractMethodNotImplemented.java
 */

abstract class AbstractMethodNotImplementedBase {
    abstract void m();
}

class AbstractMethodNotImplemented extends AbstractMethodNotImplementedBase {
    // error: not abstract and does not override abstract method m()
}
