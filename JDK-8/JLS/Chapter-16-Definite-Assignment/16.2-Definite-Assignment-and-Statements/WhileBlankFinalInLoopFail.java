/*
 * @test
 * @summary JLS 16.2.10 (Java SE 8): in "while (c) { k = 1; }" the condition
 *          c may be true again after the body assigns the blank final k, so k
 *          is not definitely unassigned before the body and the assignment
 *          is a compile-time error.
 * @compile/fail/ref=WhileBlankFinalInLoopFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US WhileBlankFinalInLoopFail.java
 */

class WhileBlankFinalInLoopFail {
    void m(boolean c) {
        final int k;
        while (c) { k = 1; }   // error: variable k might be assigned in loop
    }
}
