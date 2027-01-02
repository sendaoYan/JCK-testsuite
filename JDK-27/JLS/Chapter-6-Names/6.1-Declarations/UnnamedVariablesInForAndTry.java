/*
 * @test
 * @summary JLS 6.1: an underscore may be used to declare an unnamed local
 *          variable in a for statement (including an enhanced for statement)
 *          and in a try-with-resources statement, in addition to the local
 *          variable, exception parameter, and lambda parameter cases.
 * @run main UnnamedVariablesInForAndTry
 */

import java.util.List;

public class UnnamedVariablesInForAndTry {
    public static void main(String[] args) throws Exception {
        List<String> list = List.of("a", "b");
        int forCount = 0;
        for (var _ : list) {
            forCount++;
        }
        if (forCount != 2) throw new AssertionError("enhanced for with unnamed variable");

        int[] closed = { 0 };
        try (var _ = new AutoCloseable() {
                public void close() { closed[0]++; }
             }) {
            closed[0] += 0;
        }
        if (closed[0] != 1) throw new AssertionError("try-with-resources unnamed variable");

        System.out.println("PASS");
    }
}
