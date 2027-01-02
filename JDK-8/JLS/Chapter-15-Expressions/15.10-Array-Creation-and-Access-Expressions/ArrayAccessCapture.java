/*
 * @test
 * @summary JLS 15.10.3 (Java SE 8): the type of an array access expression
 *          is the result of applying capture conversion to the component
 *          type T; "This resulting variable, which is a component of the
 *          array, is never considered final, even if the array reference
 *          expression denoted a final variable."
 * @run main ArrayAccessCapture
 */

import java.util.Arrays;
import java.util.List;

public class ArrayAccessCapture {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    // Compile-time check: accessing a List<String>[] element yields List<String>
    static List<String> first(List<String>[] a) {
        return a[0];
    }

    public static void main(String[] args) {
        List<String>[] xs = null;
        boolean caught = false;
        try {
            List<String> s = xs[0];   // type is List<String> after capture conversion
            check(s == null, "null element unexpectedly produced");
        } catch (NullPointerException e) {
            caught = true;
        }
        check(caught, "null array reference throws NullPointerException");

        List<?>[] arr = new List<?>[2];
        arr[0] = Arrays.asList("a", "b");
        List<?> e = arr[0];   // capture of the wildcard component type
        check(e.size() == 2, "captured wildcard element type");
        check("a".equals(e.get(0)), "element value");

        final int[] f = {1};
        f[0] = 2;             // legal: the component variable is never final
        check(f[0] == 2, "final array reference component can be assigned");
        final String[] fs = {"a"};
        fs[0] = "b";
        check("b".equals(fs[0]), "final String[] component can be assigned");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
