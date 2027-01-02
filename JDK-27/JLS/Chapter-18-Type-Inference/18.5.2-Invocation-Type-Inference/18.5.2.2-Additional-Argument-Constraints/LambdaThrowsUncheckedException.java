/*
 * @test
 * @summary JLS 18.5.2.2 / 18.2.5: the additional argument constraint for a
 *          lambda argument checks the lambda's checked exceptions against the
 *          throws clause of the target function type; Supplier has no throws
 *          clause, so throwing IOException is an unreported exception.
 * @compile/fail/ref=LambdaThrowsUncheckedException.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaThrowsUncheckedException.java
 */

import java.io.IOException;
import java.util.function.Supplier;

class LambdaThrowsUncheckedException {
    static <T> void m(Supplier<T> s) { }

    void test() {
        m(() -> { throw new IOException(); });
    }
}
