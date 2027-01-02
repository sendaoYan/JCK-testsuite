/*
 * @test
 * @summary JLS 9.4.1.2: the relationship between the return type of an
 *          interface method and the return types of overridden interface
 *          methods follows JLS 8.4.8.3; an incompatible return type is a
 *          compile-time error.
 * @compile/fail/ref=InterfaceOverrideIncompatibleReturn.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceOverrideIncompatibleReturn.java
 */

interface A {
    default Object m() { return null; }
}

interface B extends A {
    default void m() {}   // error: return type void is not substitutable
}
