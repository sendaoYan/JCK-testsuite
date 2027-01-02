/*
 * @test
 * @summary JLS 15.26 (Java SE 8): the result of an assignment expression is a
 *          value, not a variable, so the left-hand operand of = must be a
 *          variable; (a = b) = c is a compile-time error.
 * @compile/fail/ref=AssignmentTargetNotVariable.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AssignmentTargetNotVariable.java
 */

class AssignmentTargetNotVariable {
    void m() {
        int a = 1, b = 2, c = 3;
        (a = b) = c;
    }
}
