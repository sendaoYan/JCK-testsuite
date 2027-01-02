/*
 * @test
 * @summary JLS 19 / 15.28.1: although the SwitchBlock grammar permits trailing
 *          switch labels, a switch expression must provide a value for every
 *          possible input; a trailing bare default label completes normally
 *          without yielding a value and is rejected.
 * @compile/fail/ref=SwitchExpressionTrailingBareLabel.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SwitchExpressionTrailingBareLabel.java
 */

class SwitchExpressionTrailingBareLabel {
    static int expr(int k) {
        return switch (k) {
            case 1: yield 1;
            default:
        };
    }
}
