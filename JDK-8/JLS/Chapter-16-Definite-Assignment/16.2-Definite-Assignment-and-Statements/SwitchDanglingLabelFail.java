/*
 * @test
 * @summary JLS 16.2.9 (Java SE 8): after a switch statement V is definitely
 *          assigned only if there are no switch labels immediately before the
 *          closing brace, or V is definitely assigned after the switch
 *          expression; a trailing "case 1:" with no statements prevents x
 *          from being definitely assigned after the switch.
 * @compile/fail/ref=SwitchDanglingLabelFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SwitchDanglingLabelFail.java
 */

class SwitchDanglingLabelFail {
    void m(int k) {
        int x;
        switch (k) {
            case 0: x = 1; break;
            default: x = 2; break;
            case 1:
        }
        int y = x;   // error: variable x might not have been initialized
    }
}
