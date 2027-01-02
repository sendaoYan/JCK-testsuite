/*
 * @test
 * @summary JLS 9.4.1.2: the relationship between the throws clause of an
 *          interface method and the throws clauses of overridden interface
 *          methods follows JLS 8.4.8.3; adding a wider checked exception is a
 *          compile-time error.
 * @compile/fail/ref=InterfaceOverrideWiderThrows.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceOverrideWiderThrows.java
 */

interface A {
    void m();
}

interface B extends A {
    void m() throws java.io.IOException;   // error: overridden method does not throw IOException
}
