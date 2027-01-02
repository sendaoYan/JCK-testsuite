/*
 * @test
 * @summary JLS 16.1.6 (definite unassignment): a blank final local assigned in
 *          every arm of a switch expression is definitely assigned after the
 *          expression, so assigning it again is a compile-time error.
 * @compile/fail/ref=SwitchExpressionBlankFinalReassignFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SwitchExpressionBlankFinalReassignFail.java
 */

class SwitchExpressionBlankFinalReassignFail {
    int m(int sel) {
        final int x;
        int r = switch (sel) {
            case 1 -> { x = 10; yield 1; }
            default -> { x = 20; yield 2; }
        };
        x = 30;   // error: variable x might already have been assigned
        return r + x;
    }
}
