/*
 * @test
 * @summary JLS 14.16: there are no non-local jumps; a continue statement whose
 *          target contains a lambda expression enclosing the continue is a
 *          compile-time error.
 * @compile/fail/ref=LambdaContinueToOuterLoopFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaContinueToOuterLoopFail.java
 */

class LambdaContinueToOuterLoopFail {
    void m() {
        for (;;) {
            Runnable r = () -> { continue; };
        }
    }
}
