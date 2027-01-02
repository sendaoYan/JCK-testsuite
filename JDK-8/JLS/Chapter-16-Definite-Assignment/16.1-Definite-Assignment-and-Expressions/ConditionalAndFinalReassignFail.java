/*
 * @test
 * @summary JLS 16.1.2 (Java SE 8): in "if (c && (k = 1) == 1) k = 2;", k is
 *          definitely assigned after the condition when true (because it is
 *          definitely assigned after the right operand when true), so assigning
 *          the blank final k again in the then-branch is a compile-time error.
 * @compile/fail/ref=ConditionalAndFinalReassignFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConditionalAndFinalReassignFail.java
 */

class ConditionalAndFinalReassignFail {
    void m(boolean c) {
        final int k;
        if (c && (k = 1) == 1) {
            k = 2;   // error: variable k might already have been assigned
        }
    }
}
