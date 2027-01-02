/*
 * @test
 * @summary JLS 15.15.4: unary minus requires its operand to be convertible to
 *          a numeric type; a String operand is a compile-time error.
 * @compile/fail/ref=UnaryMinusString.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US UnaryMinusString.java
 */

class UnaryMinusString {
    Object m() { return -"s"; }
}
