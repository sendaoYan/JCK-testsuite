/*
 * @test
 * @summary JLS 16.2.9: a variable is definitely assigned after a switch
 *          statement only if it is definitely assigned before every break that
 *          may exit the switch statement; breaking out of a default rule
 *          before the assignment leaves the variable unassigned after the
 *          switch.
 * @compile/fail/ref=ExhaustiveSwitchBreakBeforeAssignFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ExhaustiveSwitchBreakBeforeAssignFail.java
 */

class ExhaustiveSwitchBreakBeforeAssignFail {
    int m(int k, boolean b) {
        int x;
        switch (k) {
            case 1 -> x = 1;
            default -> { if (b) break; x = 2; }
        }
        return x;   // error: variable x might not have been initialized
    }
}
