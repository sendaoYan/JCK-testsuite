/*
 * @test
 * @summary JLS 14.21 (Java SE 8): a switch statement can complete normally only
 *          under one of the five listed conditions; when the switch block has a
 *          default label, its last statement group cannot complete normally,
 *          no switch label follows the last group, and no reachable break exits
 *          the switch, a statement following the switch is unreachable.
 * @compile/fail/ref=UnreachableAfterNonCompletingSwitchFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US UnreachableAfterNonCompletingSwitchFail.java
 */

class UnreachableAfterNonCompletingSwitchFail {
    void m() {
        int x = 0;
        switch (1) {
            case 1:
                x = 1;
            default:
                throw new RuntimeException();
        }
        int y = 1;   // error: unreachable statement
    }
}
