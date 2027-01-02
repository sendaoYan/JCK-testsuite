/*
 * @test
 * @summary JLS 4.12.4: a local variable that occurs as the operand of an
 *          increment operator is not effectively final and may not be captured
 *          by a lambda.
 * @compile/fail/ref=NotEffectivelyFinalIncrementFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NotEffectivelyFinalIncrementFail.java
 */

class NotEffectivelyFinalIncrementFail {
    void m() {
        int x = 1;
        x++;
        Runnable r = () -> System.out.println(x);
    }
}
