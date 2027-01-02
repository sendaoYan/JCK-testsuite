/*
 * @test
 * @summary JLS 16.2.11 (Java SE 8): a blank final assigned in the body of a
 *          do statement whose condition is not a constant true may be
 *          assigned again on the next iteration, so it is not definitely
 *          unassigned before the body and the assignment is an error.
 * @compile/fail/ref=DoBlankFinalInLoopFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US DoBlankFinalInLoopFail.java
 */

class DoBlankFinalInLoopFail {
    void m(boolean c) {
        final int k;
        do { k = 1; } while (c);   // error: variable k might be assigned in loop
    }
}
