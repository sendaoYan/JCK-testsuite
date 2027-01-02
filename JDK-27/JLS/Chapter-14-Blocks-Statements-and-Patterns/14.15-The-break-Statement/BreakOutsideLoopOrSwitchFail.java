/*
 * @test
 * @summary JLS 14.15: a break statement with no label must have an enclosing
 *          switch, while, do, or for statement.
 * @compile/fail/ref=BreakOutsideLoopOrSwitchFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US BreakOutsideLoopOrSwitchFail.java
 */

class BreakOutsideLoopOrSwitchFail {
    void m() {
        break;
    }
}
