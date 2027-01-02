/*
 * @test
 * @summary JLS 16.1.2 (Java SE 8): after a && b when true, V has the definite
 *          assignment state of b when true; the rule does not become vacuous
 *          merely because a is the constant false.  Hence in
 *          "if (false && (k = 1) == 1) k = 2;" k is definitely assigned after
 *          the condition when true, and assigning the blank final k again is
 *          a compile-time error (javac 8 agrees; this corrects the review
 *          suggestion that expected it to compile).
 * @compile/fail/ref=ConditionalAndConstantLeftFinalReassignFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConditionalAndConstantLeftFinalReassignFail.java
 */

class ConditionalAndConstantLeftFinalReassignFail {
    void m() {
        final int k;
        if (false && (k = 1) == 1) {
            k = 2;   // error: variable k might already have been assigned
        }
    }
}
