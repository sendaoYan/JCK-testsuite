/*
 * @test
 * @summary JLS 16.2.9 (Java SE 8): V must be definitely assigned before every
 *          break statement that may exit the switch statement; a break in an
 *          earlier case before the assignment leaves x not definitely
 *          assigned after the switch even though a default exists.
 * @compile/fail/ref=SwitchBreakBeforeAssignFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SwitchBreakBeforeAssignFail.java
 */

class SwitchBreakBeforeAssignFail {
    void m(int k) {
        int x;
        switch (k) {
            case 0: break;
            default: x = 1;
        }
        int y = x;   // error: variable x might not have been initialized
    }
}
