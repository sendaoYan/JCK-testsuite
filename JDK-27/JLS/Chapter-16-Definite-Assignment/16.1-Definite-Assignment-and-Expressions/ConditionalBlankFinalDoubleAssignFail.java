/*
 * @test
 * @summary JLS 16.1.5 (definite unassignment): a blank final local variable
 *          assigned in both arms of a conditional expression is definitely
 *          assigned after the expression, so assigning it again is a
 *          compile-time error.
 * @compile/fail/ref=ConditionalBlankFinalDoubleAssignFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConditionalBlankFinalDoubleAssignFail.java
 */

class ConditionalBlankFinalDoubleAssignFail {
    int m(boolean b) {
        final int k;
        int r = b ? (k = 3) : (k = 4);
        k = 5;   // error: variable k might already have been assigned
        return r + k;
    }
}
