/*
 * @test
 * @summary JLS 16.2.12.1: in the initialization part of a for statement,
 *          expression statements propagate definite assignment from left to
 *          right; the first expression statement sees the state from before
 *          the for statement, so x++ on an unassigned x is an error, while the
 *          following x = 1 is accepted because x is definitely assigned after
 *          x++.
 * @compile/fail/ref=ForInitExpressionPropagationFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ForInitExpressionPropagationFail.java
 */

class ForInitExpressionPropagationFail {
    int m() {
        int x;
        for (x++, x = 1; ; ) {
            break;
        }
        return x;
    }
}
