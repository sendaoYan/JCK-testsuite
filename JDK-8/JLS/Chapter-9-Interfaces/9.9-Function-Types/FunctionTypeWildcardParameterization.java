/*
 * @test
 * @summary JLS 9.9 (Java SE 8): the function type of a parameterized functional
 *          interface type with a wildcard argument is the function type of its
 *          non-wildcard parameterization; for ? super L the type argument is L,
 *          so Predicate<? super Integer> accepts a lambda with an Integer
 *          parameter.
 * @run main FunctionTypeWildcardParameterization
 */

import java.util.function.Predicate;

public class FunctionTypeWildcardParameterization {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        Predicate<? super Integer> p = (Integer x) -> x == 5;
        check(p.test(5), "lower-bounded wildcard parameterization uses Integer");
        check(!p.test(6), "predicate result for non-matching value");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
