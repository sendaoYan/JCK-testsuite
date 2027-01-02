/*
 * @test
 * @summary JLS 14.18 (Java SE 8): the Expression in a throw statement must
 *          denote a variable or value of a reference type assignable to
 *          Throwable (or the null reference); throwing an Object is a
 *          compile-time error.
 * @compile/fail/ref=ThrowNonThrowableFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ThrowNonThrowableFail.java
 */

class ThrowNonThrowableFail {
    int p() {
        throw new Object();   // error: Object cannot be converted to Throwable
    }
}
