/*
 * @test
 * @summary JLS 9.4.1 (Java SE 8): an interface does not inherit static methods
 *          from its superinterfaces, so a static method of a superinterface
 *          cannot be invoked through a subinterface name.
 * @compile/fail/ref=InterfaceStaticMethodNotInheritedBySubinterface.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceStaticMethodNotInheritedBySubinterface.java
 */

interface A {
    static void m() {}
}
interface B extends A {}
class InterfaceStaticMethodNotInheritedBySubinterface {
    void t() {
        B.m();   // error: cannot find symbol method m in B
    }
}
