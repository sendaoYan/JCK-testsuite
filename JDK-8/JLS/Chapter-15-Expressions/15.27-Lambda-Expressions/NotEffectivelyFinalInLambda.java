/*
 * @test
 * @summary JLS 15.27.2 (Java SE 8), cross-reference 6.5.6.1: a local variable used
 *          in a lambda body must be final or effectively final; reassigning it
 *          after capture by a simple expression name is a compile-time error.
 * @compile/fail/ref=NotEffectivelyFinalInLambda.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NotEffectivelyFinalInLambda.java
 */

class NotEffectivelyFinalInLambda {
    void m() {
        int x = 1;
        Runnable r = () -> {
            int y = x;   // captures x via a simple expression name
        };
        x = 2;   // error: local variables referenced from a lambda must be final or effectively final
    }
}
