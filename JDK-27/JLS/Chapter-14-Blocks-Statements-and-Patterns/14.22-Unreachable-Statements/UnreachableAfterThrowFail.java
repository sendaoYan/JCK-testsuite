/*
 * @test
 * @summary JLS 14.22: a throw statement cannot complete normally, so a
 *          following statement in the same block is unreachable.
 * @compile/fail/ref=UnreachableAfterThrowFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US UnreachableAfterThrowFail.java
 */

class UnreachableAfterThrowFail {
    void m() {
        throw new RuntimeException();
        int x = 1;
    }
}
