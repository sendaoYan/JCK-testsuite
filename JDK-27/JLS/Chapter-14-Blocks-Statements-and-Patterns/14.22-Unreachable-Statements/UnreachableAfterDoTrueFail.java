/*
 * @test
 * @summary JLS 14.22: a do statement whose condition is the constant true cannot
 *          complete normally, so a following statement is unreachable.
 * @compile/fail/ref=UnreachableAfterDoTrueFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US UnreachableAfterDoTrueFail.java
 */

class UnreachableAfterDoTrueFail {
    void m() {
        do { int x = 1; } while (true);
        int y = 2;
    }
}
