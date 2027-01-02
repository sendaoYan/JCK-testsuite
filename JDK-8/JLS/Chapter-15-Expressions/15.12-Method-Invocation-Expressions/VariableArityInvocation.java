/*
 * @test
 * @summary JLS 15.12.2.4 (Java SE 8): a variable arity method is applicable
 *          with fewer than n arguments (down to n-1, i.e. an empty varargs
 *          array), and generic varargs inference infers the type variable
 *          from the element types.
 * @run main VariableArityInvocation
 */

import java.util.Arrays;
import java.util.List;

public class VariableArityInvocation {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int sum(int... xs) {
        int s = 0;
        for (int x : xs) s += x;
        return s;
    }

    @SafeVarargs
    static <T> List<T> of(T... xs) { return Arrays.asList(xs); }

    static String join(String sep, String... parts) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) sb.append(sep);
            sb.append(parts[i]);
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        check(sum() == 0, "zero variable arity arguments");
        check(sum(1) == 1, "one variable arity argument");
        check(sum(1, 2, 3) == 6, "three variable arity arguments");

        check(join(",").equals(""), "n-1 arguments: fixed parameter only");
        check(join(",", "a", "b").equals("a,b"), "fixed parameter plus variable arity arguments");

        List<String> l = of("a", "b");
        String s = l.get(0);   // compile-time type String: T inferred as String
        check("a".equals(s) && l.size() == 2, "generic varargs inference yields List<String>");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
