/*
 * @test
 * @summary JLS 15.15.6: the logical complement operator ! requires its
 *          operand to be of type boolean or Boolean; an int operand is a
 *          compile-time error.
 * @compile/fail/ref=UnaryNotInt.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US UnaryNotInt.java
 */

class UnaryNotInt {
    Object m() { return !1; }
}
