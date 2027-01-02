/*
 * @test
 * @summary JLS 14.22: a break statement cannot complete normally, so a
 *          following statement in the same block is unreachable.
 * @compile/fail/ref=UnreachableAfterBreakFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US UnreachableAfterBreakFail.java
 */

class UnreachableAfterBreakFail {
    void m() {
        while (true) {
            break;
            int x = 1;
        }
    }
}
