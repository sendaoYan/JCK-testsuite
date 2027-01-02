/*
 * @test
 * @summary JLS 15.27.1: a lambda may declare more than one unnamed parameter
 *          using _, and no distinction is made between (int... x) and
 *          (int[] x) as lambda parameter lists, whether the functional
 *          interface's method is fixed arity or variable arity.
 * @run main UnnamedAndVarargsLambdaParameters
 */

import java.util.function.BiFunction;
import java.util.function.Function;

public class UnnamedAndVarargsLambdaParameters {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        BiFunction<Integer, Integer, Integer> f = (_, _) -> 1;
        check(f.apply(10, 20) == 1, "multiple unnamed parameters (_, _)");

        Function<int[], Integer> g = (int... xs) -> xs.length;
        Function<int[], Integer> h = (int[] xs) -> xs.length;
        check(g.apply(new int[] {1, 2, 3}) == 3, "(int... xs) is an array parameter");
        check(h.apply(new int[] {4}) == 1, "(int[] xs) equivalent to (int... xs)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
