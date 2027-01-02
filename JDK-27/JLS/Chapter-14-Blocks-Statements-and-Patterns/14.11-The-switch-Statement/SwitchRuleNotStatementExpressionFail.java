/*
 * @test
 * @summary JLS 14.11.2: every switch rule expression in a switch statement must
 *          be a statement expression.
 * @compile/fail/ref=SwitchRuleNotStatementExpressionFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SwitchRuleNotStatementExpressionFail.java
 */

class SwitchRuleNotStatementExpressionFail {
    void m(int k) {
        switch (k) {
            case 1 -> k + 1;
        }
    }
}
