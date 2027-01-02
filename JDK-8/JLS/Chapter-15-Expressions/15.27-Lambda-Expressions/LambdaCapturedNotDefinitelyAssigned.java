/*
 * @test
 * @summary JLS 15.27.2 (m3) (Java SE 8): a local variable used but not declared
 *          in a lambda body must be definitely assigned before the lambda body.
 *          Here y is effectively final but only assigned on one branch, so it
 *          is not definitely assigned at the lambda: compile-time error.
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
