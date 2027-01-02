/*
 * @test
 * @summary JLS 4.12.4 / 15.27.2: a local variable that is assigned more than once
 *          is not effectively final and may not be captured by a lambda.
 * @compile/fail/ref=NotEffectivelyFinalLambdaFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NotEffectivelyFinalLambdaFail.java
 */

class NotEffectivelyFinalLambdaFail {
    void m() {
        int x = 1;
        x = 2;                              // not effectively final
        Runnable r = () -> System.out.println(x);   // error: local variables referenced from a lambda must be final or effectively final
    }
}
