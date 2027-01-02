/*
 * @test
 * @summary JLS 14.22: a catch block C is unreachable if there is an earlier
 *          catch block A whose parameter type is a supertype of C's parameter
 *          type.
 * @compile/fail/ref=UnreachableCatchAlreadyCaughtFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US UnreachableCatchAlreadyCaughtFail.java
 */

class UnreachableCatchAlreadyCaughtFail {
    void m() {
        try {
            throw new RuntimeException();
        } catch (RuntimeException e) {
        } catch (IllegalStateException e) {
        }
    }
}
