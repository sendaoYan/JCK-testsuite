/*
 * @test
 * @summary JLS 14.19: the type of the Expression of a synchronized statement
 *          must be a reference type.
 * @compile/fail/ref=SynchronizedPrimitiveExpressionFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SynchronizedPrimitiveExpressionFail.java
 */

class SynchronizedPrimitiveExpressionFail {
    void m() {
        synchronized (1) { }
    }
}
