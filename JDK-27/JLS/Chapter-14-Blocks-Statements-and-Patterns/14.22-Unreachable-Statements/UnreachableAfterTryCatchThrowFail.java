/*
 * @test
 * @summary JLS 14.22: a try statement whose try block and every catch block
 *          throw cannot complete normally, so a following statement is
 *          unreachable.
 * @compile/fail/ref=UnreachableAfterTryCatchThrowFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US UnreachableAfterTryCatchThrowFail.java
 */

class UnreachableAfterTryCatchThrowFail {
    void m() {
        try {
            throw new RuntimeException();
        } catch (RuntimeException e) {
            throw e;
        }
        int y = 2;
    }
}
