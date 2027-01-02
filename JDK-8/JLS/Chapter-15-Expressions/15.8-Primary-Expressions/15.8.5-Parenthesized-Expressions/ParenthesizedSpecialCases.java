/*
 * @test
 * @summary JLS 15.8.5 (Java SE 8): (-2147483648) and (-9223372036854775808L)
 *          are legal parenthesized expressions; parentheses do not affect
 *          variable-ness or definite assignment, and a parenthesized poly
 *          expression (a lambda) inherits the target type of its context.
 * @run main ParenthesizedSpecialCases
 */

import java.util.function.Function;

public class ParenthesizedSpecialCases {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        int x = (-2147483648);
        check(x == Integer.MIN_VALUE, "(-2147483648) == Integer.MIN_VALUE");
        long l = (-9223372036854775808L);
        check(l == Long.MIN_VALUE, "(-9223372036854775808L) == Long.MIN_VALUE");

        // Parentheses preserve variable-ness and definite assignment.
        Object[] arr = null;
        check(((arr = new Object[1])) != null, "parenthesized assignment yields the assigned array");
        check(arr.length == 1, "assignment inside parentheses took effect");
        int k;
        check(((k = 4)) == 4 && k == 4, "parenthesized assignment definitely assigns k");

        // A parenthesized poly expression inherits the context's target type.
        Function<Integer, Integer> g =
                (Function<Integer, Integer>) ((v) -> v);
        check(g.apply(7) == 7, "parenthesized lambda in cast context inherits target type");
        Function<Integer, Integer> h = ((Integer v) -> v + 1);
        check(h.apply(1) == 2, "parenthesized lambda in assignment context inherits target type");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
