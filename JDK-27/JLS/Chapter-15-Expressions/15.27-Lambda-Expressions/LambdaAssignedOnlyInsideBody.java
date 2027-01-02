/*
 * @test
 * @summary JLS 15.27.2 (m8): a local variable assigned only inside a lambda
 *          body is not effectively final and is not definitely assigned
 *          before the lambda body; a compile-time error occurs.
 * @compile/fail/ref=LambdaAssignedOnlyInsideBody.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaAssignedOnlyInsideBody.java
 */

import java.util.function.Supplier;

class LambdaAssignedOnlyInsideBody {
    static void foo(Supplier<Integer> s) { }
    void m8() {
        int y;
        foo(() -> y = 1);
    }
}
