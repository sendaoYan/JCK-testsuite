/*
 * @test
 * @summary JLS 15.27.2 (m3): any local variable used but not declared in a
 *          lambda body must be definitely assigned before the lambda body, or
 *          a compile-time error occurs.
 * @compile/fail/ref=LambdaCapturedNotDefinitelyAssigned.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaCapturedNotDefinitelyAssigned.java
 */

import java.util.function.Supplier;

class LambdaCapturedNotDefinitelyAssigned {
    static void foo(Supplier<Integer> s) { }
    void m3(int x, boolean flag) {
        int y;
        if (flag) y = 1;
        foo(() -> x + y);
    }
}
