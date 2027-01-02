/*
 * @test
 * @summary JLS 14.14.2 (Java SE 8): the declared type of the enhanced for
 *          variable determines the conversion applied to each element (e.g.
 *          unboxing Integer to int); a label on an enhanced for statement is
 *          preserved by its translation so labeled continue targets it; the
 *          array or Iterable expression is evaluated exactly once.
 * @run main EnhancedForSemantics
 */

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EnhancedForSemantics {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    static int arrayExprCount;

    static int[] arrayWithSideEffect() {
        arrayExprCount++;
        return new int[] {1, 2, 3};
    }

    static int iterableExprCount;

    static List<Integer> iterableWithSideEffect() {
        iterableExprCount++;
        return Arrays.asList(4, 5);
    }

    public static void main(String[] args) {
        // Example 14.14-2: Iterable<Integer> unboxed to int loop variable.
        Map<String, Integer> histogram = new HashMap<>();
        histogram.put("a", 3);
        histogram.put("b", 4);
        int total = 0;
        for (int i : histogram.values())
            total += i;
        check(total == 7, "values() elements unboxed to int");

        // Declared type Object yields boxed Integer elements.
        int boxedCount = 0;
        for (Object o : histogram.values()) {
            check(o instanceof Integer, "Object loop variable sees Integer element");
            boxedCount++;
        }
        check(boxedCount == 2, "iterated all entries");

        // Label on an enhanced for statement is preserved through translation.
        List<String> list = Arrays.asList("a", "b", "c");
        StringBuilder sb = new StringBuilder();
        l:
        for (String s : list) {
            if ("b".equals(s))
                continue l;
            sb.append(s);
        }
        check("ac".equals(sb.toString()), "labeled continue targets enhanced for: " + sb);

        // The array expression is evaluated exactly once.
        arrayExprCount = 0;
        int sum = 0;
        for (int v : arrayWithSideEffect()) {
            sum += v;
        }
        check(sum == 6 && arrayExprCount == 1,
                "array expression evaluated once: " + arrayExprCount);

        // The Iterable expression is evaluated exactly once.
        iterableExprCount = 0;
        sum = 0;
        for (int v : iterableWithSideEffect()) {
            sum += v;
        }
        check(sum == 9 && iterableExprCount == 1,
                "Iterable expression evaluated once: " + iterableExprCount);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
