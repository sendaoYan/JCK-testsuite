/*
 * @test
 * @summary JLS 16.1.8 (Java SE 8): after an assignment expression whose
 *          left-hand side is a blank final V, V is definitely assigned (and not
 *          definitely unassigned), so assigning V again is a compile-time error.
 * @compile/fail/ref=AssignmentExprFinalReassignFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AssignmentExprFinalReassignFail.java
 */

class AssignmentExprFinalReassignFail {
    void m() {
        final int k;
        int y = (k = 1) + 0;   // k is definitely assigned here
        k = 2;                 // error: variable k might already have been assigned
    }
}
