/*
 * @test
 * @summary JLS 15.13.1 (Java SE 8): "It is a compile-time error if the
 *          method reference expression has the form super :: Identifier ...
 *          and the compile-time declaration is abstract."
 * @compile/fail/ref=MethodReferenceSuperAbstract.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MethodReferenceSuperAbstract.java
 */

abstract class MrSuperAbstractBase {
    abstract void m();
}

class MethodReferenceSuperAbstract extends MrSuperAbstractBase {
    void m() { }

    void n() {
        Runnable r = super::m;   // error: abstract method m() in MrSuperAbstractBase cannot be accessed directly
    }
}
