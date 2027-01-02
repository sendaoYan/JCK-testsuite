/*
 * @test
 * @summary JLS 14.17: it is a compile-time error if the return target contains
 *          a switch expression that encloses the return statement.
 * @compile/fail/ref=ReturnInSwitchExpressionFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ReturnInSwitchExpressionFail.java
 */

class ReturnInSwitchExpressionFail {
    int m(int x) {
        return switch (x) {
            case 1 -> 1;
            default -> { return 2; }
        };
    }
}
