/*
 * @test
 * @summary JLS 14.21 (Java SE 8): a while statement whose condition is the
 *          constant expression true can complete normally only if there is a
 *          reachable break exiting it; with no break, a statement following it
 *          is unreachable and is a compile-time error.
 * @compile/fail/ref=UnreachableAfterInfiniteWhileFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US UnreachableAfterInfiniteWhileFail.java
 */

class UnreachableAfterInfiniteWhileFail {
    void m() {
        while (true) {
        }
        int x = 1;   // error: unreachable statement
    }
}
