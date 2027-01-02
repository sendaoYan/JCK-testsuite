/*
 * @test
 * @summary JLS 15.15.6 (Java SE 8): the operand of the logical complement
 *          operator ! must be of type boolean or Boolean; an int operand is a
 *          compile-time error.
 * @compile/fail/ref=UnaryNotInt.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US UnaryNotInt.java
 */

class UnaryNotInt {
    boolean m() { return !1; }
}
