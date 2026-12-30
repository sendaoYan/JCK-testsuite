/*
 * @test
 * @summary JLS 14.11.1: no two case constants associated with a switch block may
 *          have the same value.
 * @compile/fail/ref=SwitchDuplicateCaseFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SwitchDuplicateCaseFail.java
 */

class SwitchDuplicateCaseFail {
    void m(int v) {
        switch (v) {
            case 1: break;
            case 1: break;   // error: duplicate case label
        }
    }
}
