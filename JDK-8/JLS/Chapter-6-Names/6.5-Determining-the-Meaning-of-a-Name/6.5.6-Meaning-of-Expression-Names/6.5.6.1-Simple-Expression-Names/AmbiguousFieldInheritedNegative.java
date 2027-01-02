/*
 * @test
 * @summary JLS 6.5.6.1 (Java SE 8): for a simple expression name there must be
 *          exactly one declaration denoting a local variable, parameter, or
 *          field visible at the point; two inherited interface fields named x
 *          make the simple name ambiguous.
 * @compile/fail/ref=AmbiguousFieldInheritedNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AmbiguousFieldInheritedNegative.java
 */

interface A { int x = 1; }
interface B { int x = 2; }

class AmbiguousFieldInheritedNegative implements A, B {
    int v = x;
}
