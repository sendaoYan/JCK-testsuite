/*
 * @test
 * @summary JLS 15.15.5 (Java SE 8): the operand of ~ must be convertible to a
 *          primitive integral type; a double operand is a compile-time error.
 * @compile/fail/ref=UnaryComplementDouble.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US UnaryComplementDouble.java
 */

class UnaryComplementDouble {
    int m() { return ~1.5; }
}
