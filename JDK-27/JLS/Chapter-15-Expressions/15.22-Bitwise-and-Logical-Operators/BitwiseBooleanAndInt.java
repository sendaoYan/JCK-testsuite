/*
 * @test
 * @summary JLS 15.22: the operands of &, ^ and | must both be convertible
 *          to an integral type or both be boolean; mixing boolean and int is
 *          a compile-time error.
 * @compile/fail/ref=BitwiseBooleanAndInt.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US BitwiseBooleanAndInt.java
 */

class BitwiseBooleanAndInt {
    boolean m() { return true & 1; }
}
