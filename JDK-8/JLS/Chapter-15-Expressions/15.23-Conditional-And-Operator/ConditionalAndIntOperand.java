/*
 * @test
 * @summary JLS 15.23 (Java SE 8): each operand of the conditional-and operator
 *          && must be of type boolean or Boolean, or a compile-time error
 *          occurs.
 * @compile/fail/ref=ConditionalAndIntOperand.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConditionalAndIntOperand.java
 */

class ConditionalAndIntOperand {
    boolean m() { return 1 && true; }
}
