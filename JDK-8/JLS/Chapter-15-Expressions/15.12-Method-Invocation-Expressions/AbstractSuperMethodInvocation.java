/*
 * @test
 * @summary JLS 15.12.3 (Java SE 8): "If the form is super . Identifier, then
 *          it is a compile-time error if the compile-time declaration is
 *          abstract."  Here the superclass method m() is overridden in the
 *          subclass, but super.m() still resolves to the abstract
 *          superclass declaration.
 * @compile/fail/ref=AbstractSuperMethodInvocation.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AbstractSuperMethodInvocation.java
 */

abstract class AbstractBase {
    abstract void m();
}

class AbstractSuperMethodInvocation extends AbstractBase {
    void m() { }

    void n() {
        super.m();   // error: abstract method m() in AbstractBase cannot be accessed directly
    }
}
