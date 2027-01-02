/*
 * @test
 * @summary JLS 6.5.6.1 / 15.27.2 (Java SE 8): an effectively-final local variable
 *          may be captured by a simple expression name inside a lambda body.
 * @run main EffectivelyFinalInLambda
 */

import java.util.function.IntSupplier;

public class EffectivelyFinalInLambda {
    static int passed = 0;
    static void check(boolean c, String w) { if (c) passed++; else throw new AssertionError(w); }

    public static void main(String[] args) {
        int x = 10;             // effectively final (never reassigned)
        IntSupplier s = () -> x;   // x captured by a simple expression name inside the lambda body
        check(s.getAsInt() == 10, "effectively final local captured by simple name in lambda");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
