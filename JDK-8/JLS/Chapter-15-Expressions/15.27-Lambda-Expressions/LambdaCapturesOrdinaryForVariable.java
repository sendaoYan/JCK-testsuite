/*
 * @test
 * @summary JLS 15.27.2 (m10) (Java SE 8): the effectively final restriction
 *          includes standard loop variables, which are incremented and hence
 *          not effectively final; capturing one in a lambda is a compile-time
 *          error.
 * @compile/fail/ref=LambdaCapturesOrdinaryForVariable.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaCapturesOrdinaryForVariable.java
 */

class LambdaCapturesOrdinaryForVariable {
    void m10() {
        for (int i = 0; i < 3; i++) {
            Runnable r = () -> { int z = i; };
        }
    }
}
