/*
 * @test
 * @summary JLS 18.5.2.2: additional argument constraints are generated for
 *          poly expressions nested in argument expressions, including lambda
 *          expressions passed to generic methods and nested lambdas, so the
 *          target type determines the type of the nested lambda expressions.
 * @run main AdditionalArgumentConstraints
 */

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Function;

public class AdditionalArgumentConstraints {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        List<Callable<String>> c = Arrays.asList(() -> "a");
        check("a".equals(c.get(0).call()),
              "lambda argument constrained by Arrays.asList target");
        List<Callable<String>> c2 = Collections.singletonList(() -> "a");
        check("a".equals(c2.get(0).call()),
              "lambda argument constrained by singletonList target");
        Function<Integer, Function<Integer, Integer>> f = x -> y -> x + y;
        check(f.apply(1).apply(2) == 3, "nested lambda inference");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
