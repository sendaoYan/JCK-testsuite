/*
 * @test
 * @summary JLS 16.1.5: for a non-boolean conditional expression a ? b : c,
 *          V is definitely assigned after the expression iff V is definitely
 *          assigned after both b and c; assigning V in only one arm leaves it
 *          unassigned after the expression.
 * @compile/fail/ref=ConditionalOperatorOneArmAssignFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConditionalOperatorOneArmAssignFail.java
 */

class ConditionalOperatorOneArmAssignFail {
    int m(boolean b) {
        int x;
        int y = b ? 1 : (x = 2);
        return x + y;   // error: variable x might not have been initialized
    }
}
