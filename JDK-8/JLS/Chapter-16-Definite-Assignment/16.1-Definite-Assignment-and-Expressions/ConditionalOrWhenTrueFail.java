/*
 * @test
 * @summary JLS 16.1.3 (Java SE 8): V is definitely assigned after a || b when
 *          true iff it is definitely assigned after a when true AND after b
 *          when true.  In "if (v < 0 || (k = 1) > 0)" the left operand does
 *          not assign k when true, so k is not definitely assigned in the
 *          then-branch.
 * @compile/fail/ref=ConditionalOrWhenTrueFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConditionalOrWhenTrueFail.java
 */

class ConditionalOrWhenTrueFail {
    void m(int v) {
        int k;
        if (v < 0 || (k = 1) > 0) {
            int y = k;   // error: variable k might not have been initialized
        }
    }
}
