/*
 * @test
 * @summary JLS 9.4 (Java SE 8): it is a compile-time error if an interface
 *          method is declared with more than one of the modifiers abstract,
 *          default, or static.
 * @compile/fail/ref=InterfaceMethodStaticDefaultConflict.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceMethodStaticDefaultConflict.java
 */

interface InterfaceMethodStaticDefaultConflict {
    static default void m() {}   // error: illegal combination of modifiers
}
