/*
 * @test
 * @summary JLS 14.14.2 (Example 14.14-2): an enhanced for statement over an
 *          Iterable of Integer unboxes each element when the loop variable is
 *          declared int.
 * @run main EnhancedForUnboxingExample
 */

import java.util.HashMap;
import java.util.Map;

public class EnhancedForUnboxingExample {
    public static void main(String[] args) {
        Map<String, Integer> histogram = new HashMap<>();
        histogram.put("a", 1);
        histogram.put("b", 2);
        histogram.put("c", 3);
        double total = 0;
        for (int i : histogram.values())
            total += i;
        if (total != 6.0) throw new AssertionError("total == " + total);

        int entries = 0;
        for (Map.Entry<String, Integer> e : histogram.entrySet()) {
            if (!histogram.get(e.getKey()).equals(e.getValue()))
                throw new AssertionError("entry mismatch: " + e);
            entries++;
        }
        if (entries != 3) throw new AssertionError("entries == " + entries);
        System.out.println("PASS");
    }
}
