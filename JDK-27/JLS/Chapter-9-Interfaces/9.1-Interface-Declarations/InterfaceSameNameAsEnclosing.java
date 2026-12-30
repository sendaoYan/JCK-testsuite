/*
 * @test
 * @summary JLS 9.1: it is a compile-time error if an interface has the same simple
 *          name as any of its enclosing classes or interfaces.
 * @compile/fail/ref=InterfaceSameNameAsEnclosing.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceSameNameAsEnclosing.java
 */

class Outer {
    interface Outer {}   // error: duplicate name within Outer
}
