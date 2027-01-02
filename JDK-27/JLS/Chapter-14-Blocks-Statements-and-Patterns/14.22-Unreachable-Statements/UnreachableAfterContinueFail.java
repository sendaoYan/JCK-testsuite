/*
 * @test
 * @summary JLS 14.22: a continue statement cannot complete normally, so a
 *          following statement in the same block is unreachable.
 * @compile/fail/ref=UnreachableAfterContinueFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US UnreachableAfterContinueFail.java
 */

class UnreachableAfterContinueFail {
    void m() {
        for (;;) {
            continue;
            int x = 1;
        }
    }
}
