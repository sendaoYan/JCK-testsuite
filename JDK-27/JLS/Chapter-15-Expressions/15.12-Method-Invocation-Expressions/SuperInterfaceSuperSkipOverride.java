/*
 * @test
 * @summary JLS 15.12.1: there is no syntax for a superinterface method
 *          invocation of a lexically enclosing class declaration
 *          (Subclass3.Superinterface.super.foo() in the example is illegal).
 * @compile/fail/ref=SuperInterfaceSuperSkipOverride.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SuperInterfaceSuperSkipOverride.java
 */

interface Superinterface {
    default void foo() { }
}

class Subclass3 implements Superinterface {
    public void foo() { throw new UnsupportedOperationException(); }
    Runnable tweak = new Runnable() {
        public void run() {
            Subclass3.Superinterface.super.foo();
        }
    };
}
