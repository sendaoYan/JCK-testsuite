/*
 * @test
 * @summary JLS 14.15: there are no non-local jumps; a break statement whose
 *          target contains a lambda expression enclosing the break is a
 *          compile-time error.
 * @compile/fail/ref=LambdaBreakToOuterLoopFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaBreakToOuterLoopFail.java
 */

class LambdaBreakToOuterLoopFail {
    void m() {
        for (;;) {
            Runnable r = () -> { break; };
        }
    }
}
