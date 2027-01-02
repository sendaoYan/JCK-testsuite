/*
 * @test
 * @summary JLS 16.1.6: a variable is definitely assigned after a switch
 *          expression only if it is definitely assigned after the switch rule
 *          expression or yield expression of every switch rule; one rule that
 *          does not assign it leaves it unassigned after the switch expression.
 * @compile/fail/ref=SwitchExpressionRuleMissingAssignFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SwitchExpressionRuleMissingAssignFail.java
 */

class SwitchExpressionRuleMissingAssignFail {
    int m(int k) {
        int x;
        int r = switch (k) {
            case 1 -> { x = 10; yield 1; }
            default -> 2;
        };
        return x + r;   // error: variable x might not have been initialized
    }
}
