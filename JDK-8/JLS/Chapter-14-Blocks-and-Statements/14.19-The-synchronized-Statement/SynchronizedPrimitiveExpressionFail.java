/*
 * @test
 * @summary JLS 14.19 (Java SE 8): the type of the Expression in a synchronized
 *          statement must be a reference type, or a compile-time error occurs.
 * @compile/fail/ref=SynchronizedPrimitiveExpressionFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SynchronizedPrimitiveExpressionFail.java
 */

class SynchronizedPrimitiveExpressionFail {
    void m() {
        synchronized (1) {   // error: unexpected type, required reference, found int
        }
    }
}
