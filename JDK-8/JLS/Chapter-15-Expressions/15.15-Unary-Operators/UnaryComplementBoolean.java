/*
 * @test
 * @summary JLS 15.15.5 (Java SE 8): the operand of ~ must be convertible to a
 *          primitive integral type; a boolean operand is a compile-time error.
 * @compile/fail/ref=UnaryComplementBoolean.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US UnaryComplementBoolean.java
 */

class UnaryComplementBoolean {
    boolean m() { return ~true; }
}
