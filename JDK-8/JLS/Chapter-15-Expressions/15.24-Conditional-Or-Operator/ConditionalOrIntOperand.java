/*
 * @test
 * @summary JLS 15.24 (Java SE 8): each operand of the conditional-or operator
 *          || must be of type boolean or Boolean, or a compile-time error
 *          occurs.
 * @compile/fail/ref=ConditionalOrIntOperand.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConditionalOrIntOperand.java
 */

class ConditionalOrIntOperand {
    boolean m() { return 1 || true; }
}
