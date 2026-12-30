/*
 * @test
 * @summary JLS 14.18: the expression of a throw statement must be assignable to
 *          Throwable (or be the null reference).
 * @compile/fail/ref=ThrowNonThrowableFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ThrowNonThrowableFail.java
 */

class ThrowNonThrowableFail {
    void m() {
        throw new Object();   // error: Object cannot be converted to Throwable
    }
}
