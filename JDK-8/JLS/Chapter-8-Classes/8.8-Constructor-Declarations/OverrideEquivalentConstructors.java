/*
 * @test
 * @summary JLS 8.8.2 (Java SE 8): it is a compile-time error to declare two
 *          constructors with override-equivalent signatures in a class.
 * @compile/fail/ref=OverrideEquivalentConstructors.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US OverrideEquivalentConstructors.java
 */

class OverrideEquivalentConstructors {
    OverrideEquivalentConstructors(int x) {}
    OverrideEquivalentConstructors(int y) {}   // error: duplicate constructor
}
