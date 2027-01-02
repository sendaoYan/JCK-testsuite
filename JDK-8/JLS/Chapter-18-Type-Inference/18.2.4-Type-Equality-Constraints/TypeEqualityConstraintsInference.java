/*
 * @test
 * @summary JLS 18.2.4 (Java SE 8): a type equality constraint <S = T> for
 *          array types S'[] and T'[] reduces to <S' = T'>, recursively for
 *          nested arrays; this lets Arrays.asList infer T = int[] for an
 *          int[] argument and T = List<String> for a List<String> argument.
 * @run main TypeEqualityConstraintsInference
 */

import java.util.Arrays;
import java.util.List;

public class TypeEqualityConstraintsInference {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) {
        List<int[]> l = Arrays.asList(new int[] {1, 2});
        check(l.size() == 1, "one element");
        int[] a = l.get(0);
        check(a.length == 2 && a[0] == 1 && a[1] == 2, "T inferred as int[]");

        List<List<String>> ll = Arrays.asList(Arrays.asList("a"));
        check(ll.size() == 1 && "a".equals(ll.get(0).get(0)),
                "T inferred as List<String>");

        // Nested generic equality: List<List<List<String>>>.
        List<List<List<String>>> lll = Arrays.asList(Arrays.asList(Arrays.asList("z")));
        check("z".equals(lll.get(0).get(0).get(0)), "T inferred as List<List<String>>");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
