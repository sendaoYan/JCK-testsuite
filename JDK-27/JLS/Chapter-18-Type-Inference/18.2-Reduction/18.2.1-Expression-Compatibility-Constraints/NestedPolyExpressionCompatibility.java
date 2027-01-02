/*
 * @test
 * @summary JLS 18.2.1: a poly expression passed as an argument to a generic
 *          invocation lifts the bounds of the nested invocation; nested class
 *          instance creation and method invocations, parenthesized expressions,
 *          conditional expressions, and switch expressions reduce to their
 *          contained expressions' compatibility constraints.
 * @run main NestedPolyExpressionCompatibility
 */

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class NestedPolyExpressionCompatibility {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static List<String> conditional(boolean b) {
        return b ? Collections.singletonList("a") : Collections.singletonList("b");
    }

    static List<String> parenthesized() {
        return (Collections.singletonList("p"));
    }

    static List<String> switchExpr(int k) {
        return switch (k) {
            case 0 -> Collections.singletonList("zero");
            default -> Collections.singletonList("other");
        };
    }

    public static void main(String[] args) {
        List<String> ls = new ArrayList<>(Collections.emptyList());
        check(ls.isEmpty(), "nested diamond and emptyList infer List<String>");
        ProcessBuilder pb = new ProcessBuilder(Collections.emptyList());
        check(pb.command().isEmpty(),
              "ProcessBuilder constructor accepts inferred List<String>");
        check("a".equals(conditional(true).get(0)), "conditional poly invocation");
        check("b".equals(conditional(false).get(0)), "conditional poly invocation false branch");
        check("p".equals(parenthesized().get(0)), "parenthesized poly invocation");
        check("zero".equals(switchExpr(0).get(0)), "switch expression poly invocation");
        check("other".equals(switchExpr(1).get(0)), "switch expression default branch");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
