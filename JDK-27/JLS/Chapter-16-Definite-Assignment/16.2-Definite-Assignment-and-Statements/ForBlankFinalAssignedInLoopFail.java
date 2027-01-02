/*
 * @test
 * @summary JLS 16.2.12: a blank final local assigned in a for body is not
 *          definitely unassigned before the body because the body may execute
 *          again after the assignment; javac rejects the assignment.
 * @compile/fail/ref=ForBlankFinalAssignedInLoopFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ForBlankFinalAssignedInLoopFail.java
 */

class ForBlankFinalAssignedInLoopFail {
    void m() {
        final int k;
        for (int i = 0; i < 3; i++) {
            k = 1;   // error: variable k might be assigned in loop
        }
    }
}
