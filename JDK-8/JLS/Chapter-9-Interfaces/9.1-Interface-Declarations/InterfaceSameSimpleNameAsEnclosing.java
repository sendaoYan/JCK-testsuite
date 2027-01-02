/*
 * @test
 * @summary JLS 9.1 (Java SE 8): it is a compile-time error if an interface has
 *          the same simple name as any of its enclosing classes or interfaces.
 * @compile/fail/ref=InterfaceSameSimpleNameAsEnclosing.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceSameSimpleNameAsEnclosing.java
 */

interface InterfaceSameSimpleNameAsEnclosing {
    interface InterfaceSameSimpleNameAsEnclosing {}   // error: already defined
}
