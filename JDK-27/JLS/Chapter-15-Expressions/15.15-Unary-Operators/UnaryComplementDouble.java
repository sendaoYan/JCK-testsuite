/*
 * @test
 * @summary JLS 15.15.5: the bitwise complement operator ~ requires its
 *          operand to be convertible to an integral type; a double operand
 *          is a compile-time error.
 * @compile/fail/ref=UnaryComplementDouble.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US UnaryComplementDouble.java
 */

class UnaryComplementDouble {
    Object m() { return ~1.5; }
}
