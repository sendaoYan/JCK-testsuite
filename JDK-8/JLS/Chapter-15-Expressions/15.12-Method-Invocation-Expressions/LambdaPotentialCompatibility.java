/*
 * @test
 * @summary JLS 15.12.2.1 (Java SE 8): a lambda expression is potentially
 *          compatible with a functional interface type when the arity of the
 *          function type matches the lambda arity and the body shape fits
 *          (statement expression / void-compatible block for void, value
 *          expression for a non-void result).
 * @run main LambdaPotentialCompatibility
 */

import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

public class LambdaPotentialCompatibility {
    static int passed;
    static final StringBuilder log = new StringBuilder();

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class ExplicitTypeArgs {
        static <T> T id(T x) { return x; }
        String call() {
            return ExplicitTypeArgs.<String>id("s");
        }
    }

    public static void main(String[] args) {
        Function<String, List<String>> g = s -> Collections.singletonList(s);
        check("a".equals(g.apply("a").get(0)), "value-compatible expression lambda");

        Consumer<String> c = s -> log.append(s);
        c.accept("v");
        check("v".equals(log.toString()), "statement-expression lambda is void-compatible");

        Function<String, Integer> h = s -> s.length();
        check(h.apply("abc") == 3, "non-void function type with expression body");

        check("s".equals(new ExplicitTypeArgs().call()),
                "explicit type argument count equal to the number of type parameters");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
