/*
 * @test
 * @summary JLS 16.1.2 (definite unassignment): after an if without else, V is
 *          definitely unassigned iff it is definitely unassigned after the
 *          then-statement and after the condition when false; a blank final
 *          assigned in the right operand of && is definitely assigned before
 *          the then-statement, so assigning it again afterward is an error.
 * @compile/fail/ref=ConditionalAndBlankFinalDoubleAssignFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConditionalAndBlankFinalDoubleAssignFail.java
 */

class ConditionalAndBlankFinalDoubleAssignFail {
    void m(boolean b) {
        final int k;
        if (b && (k = 1) == 1) { }
        k = 2;   // error: variable k might already have been assigned
    }
}
