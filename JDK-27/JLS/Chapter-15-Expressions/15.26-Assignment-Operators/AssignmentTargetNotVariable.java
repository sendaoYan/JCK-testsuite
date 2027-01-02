/*
 * @test
 * @summary JLS 15.26.2: the left-hand operand of an assignment must be a
 *          variable; a numeric literal is a value and cannot be assigned to.
 * @compile/fail/ref=AssignmentTargetNotVariable.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AssignmentTargetNotVariable.java
 */

class AssignmentTargetNotVariable {
    void m() {
        int y = (1 = 2);
    }
}
