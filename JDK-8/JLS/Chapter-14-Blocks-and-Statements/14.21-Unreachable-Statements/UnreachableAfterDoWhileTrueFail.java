/*
 * @test
 * @summary JLS 14.21 (Java SE 8): a do statement whose condition is the
 *          constant expression true and whose body can complete normally
 *          cannot complete normally (no break or continue exits it), so a
 *          statement following it is unreachable and is a compile-time error.
 * @compile/fail/ref=UnreachableAfterDoWhileTrueFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US UnreachableAfterDoWhileTrueFail.java
 */

class UnreachableAfterDoWhileTrueFail {
    void m() {
        int x = 1;
        do {
            x = 1;
        } while (true);
        int y = x;   // error: unreachable statement
    }
}
