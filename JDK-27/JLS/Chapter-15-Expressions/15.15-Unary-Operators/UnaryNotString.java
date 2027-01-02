/*
 * @test
 * @summary JLS 15.15.6: the logical complement operator ! requires its
 *          operand to be of type boolean or Boolean; a String operand is a
 *          compile-time error.
 * @compile/fail/ref=UnaryNotString.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US UnaryNotString.java
 */

class UnaryNotString {
    Object m() { return !"s"; }
}
