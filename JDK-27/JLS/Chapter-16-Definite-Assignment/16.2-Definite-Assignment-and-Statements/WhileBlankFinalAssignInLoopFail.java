/*
 * @test
 * @summary JLS 16.2.10: without a break, the body of a while loop may execute
 *          again after assigning a blank final local, so the variable is not
 *          definitely unassigned before the assignment; javac rejects it.
 * @compile/fail/ref=WhileBlankFinalAssignInLoopFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US WhileBlankFinalAssignInLoopFail.java
 */

class WhileBlankFinalAssignInLoopFail {
    void m(boolean b) {
        final int k;
        while (b) {
            k = 1;   // error: variable k might be assigned in loop
        }
    }
}
