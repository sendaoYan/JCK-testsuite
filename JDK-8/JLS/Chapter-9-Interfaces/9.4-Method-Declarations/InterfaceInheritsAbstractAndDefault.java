/*
 * @test
 * @summary JLS 9.4.1.3 (Java SE 8): if an interface inherits a default method
 *          whose signature is override-equivalent with another inherited
 *          method, a compile-time error occurs, even when the other method is
 *          abstract.
 * @compile/fail/ref=InterfaceInheritsAbstractAndDefault.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceInheritsAbstractAndDefault.java
 */

interface A {
    default void m() {}
}
interface B {
    void m();
}
interface C extends A, B {}   // error: types A and B are incompatible
