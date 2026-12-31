/*
 * @test
 * @summary JLS 6.1: a declaration may use the keyword _ (underscore) in place of
 *          an identifier to declare an unnamed local variable, unnamed exception
 *          parameter, or unnamed lambda parameter. Such an entity cannot be
 *          referred to by name, so the underscore may be reused in one scope.
 * @run main UnnamedVariables
 */

import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class UnnamedVariables {
    static int passed;
    static int singleLambdaRuns;
    static int biLambdaRuns;
    static boolean exceptionCaught;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        // Unnamed local variables may be declared more than once in one scope.
        int _ = 1;
        int _ = 2;

        // Unnamed lambda parameter (single): the lambda body must run.
        Consumer<Integer> c = _ -> { singleLambdaRuns++; };
        c.accept(3);
        check(singleLambdaRuns == 1, "single unnamed lambda parameter invoked exactly once");

        // Unnamed lambda parameters (two): the body must run for each pair.
        BiConsumer<Integer, Integer> bc = (_, _) -> { biLambdaRuns++; };
        bc.accept(1, 2);
        check(biLambdaRuns == 1, "two unnamed lambda parameters invoked exactly once");

        // Unnamed exception parameter: the catch clause must actually run.
        try {
            throw new IllegalStateException("boom");
        } catch (IllegalStateException _) {
            exceptionCaught = true;   // the exception object is not referred to by name
        }
        check(exceptionCaught, "unnamed exception parameter caught");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
