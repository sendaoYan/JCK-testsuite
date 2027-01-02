/*
 * @test
 * @summary JLS 4.12.4 (Java SE 8): for a local variable whose declarator
 *          lacks an initializer to be effectively final, every assignment
 *          must occur when it is definitely unassigned; x = 2 below may occur
 *          after x was already assigned in the if branch, so x is not
 *          effectively final and cannot be captured by a lambda.
 * @compile/fail/ref=EffectivelyFinalUninitializedConditional.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EffectivelyFinalUninitializedConditional.java
 */

class EffectivelyFinalUninitializedConditional {
    void m(boolean c) {
        int x;
        if (c) x = 1;
        x = 2;
        Runnable r = () -> System.out.println(x);
    }
}
