/*
 * @test
 * @summary JLS 15.15.3: unary plus requires its operand to be convertible to
 *          a numeric type; a String operand is a compile-time error.
 * @compile/fail/ref=UnaryPlusString.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US UnaryPlusString.java
 */

class UnaryPlusString {
    Object m() { return +"s"; }
}
