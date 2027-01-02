/*
 * @test
 * @summary JLS 14.22: a switch statement whose switch rules all throw cannot
 *          complete normally, so a following statement is unreachable.
 * @compile/fail/ref=UnreachableAfterExhaustiveSwitchThrowFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US UnreachableAfterExhaustiveSwitchThrowFail.java
 */

class UnreachableAfterExhaustiveSwitchThrowFail {
    void m(int k) {
        switch (k) {
            case 1 -> throw new RuntimeException();
            default -> throw new RuntimeException();
        }
        int y = 2;
    }
}
