/*
 * @test
 * @summary JLS 15.27.2 (m10): the effectively final restriction includes
 *          ordinary for loop variables, which are incremented and therefore
 *          not effectively final; capturing one in a lambda is a compile-time
 *          error.
 * @compile/fail/ref=LambdaCapturesOrdinaryForVariable.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaCapturesOrdinaryForVariable.java
 */

import java.util.function.Supplier;

class LambdaCapturesOrdinaryForVariable {
    static void foo(Supplier<Integer> s) { }
    void m10(int[] arr) {
        for (int i = 0; i < arr.length; i++) {
            foo(() -> arr[i]);
        }
    }
}
