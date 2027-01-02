/*
 * @test
 * @summary JLS 15.12.3: for a method invocation of the form super.Identifier,
 *          it is a compile-time error if the compile-time declaration is
 *          abstract.
 * @compile/fail/ref=SuperAbstractMethodInvocation.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SuperAbstractMethodInvocation.java
 */

abstract class AbstractBase {
    abstract void m();
}

class SuperAbstractMethodInvocation extends AbstractBase {
    void m() {
        super.m();   // error: abstract method cannot be accessed directly
    }
}
