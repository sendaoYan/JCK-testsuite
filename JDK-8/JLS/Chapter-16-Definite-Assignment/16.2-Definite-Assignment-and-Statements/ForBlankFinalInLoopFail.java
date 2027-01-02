/*
 * @test
 * @summary JLS 16.2.12 (Java SE 8): in a for statement with a condition
 *          expression the body may execute more than once, so a blank final
 *          assigned in the body is not definitely unassigned before the
 *          condition part and the assignment is a compile-time error.
 *          (For "for (;;) { k = 1; break; }" javac 8 accepts the single
 *          assignment; the condition is what makes this case an error.)
 * @compile/fail/ref=ForBlankFinalInLoopFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ForBlankFinalInLoopFail.java
 */

class ForBlankFinalInLoopFail {
    void m(boolean c) {
        final int k;
        for (; c; ) { k = 1; }   // error: variable k might be assigned in loop
    }
}
