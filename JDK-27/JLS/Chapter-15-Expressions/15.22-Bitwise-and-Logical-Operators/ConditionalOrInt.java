/*
 * @test
 * @summary JLS 15.24: each operand of || must be of type boolean or Boolean;
 *          an int left operand is a compile-time error.
 * @compile/fail/ref=ConditionalOrInt.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConditionalOrInt.java
 */

class ConditionalOrInt {
    boolean m() { return 1 || true; }
}
