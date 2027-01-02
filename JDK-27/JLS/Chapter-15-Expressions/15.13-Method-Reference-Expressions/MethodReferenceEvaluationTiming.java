/*
 * @test
 * @summary JLS 15.13.3: when a method reference begins with an ExpressionName
 *          or Primary, that subexpression is evaluated immediately when the
 *          method reference expression is evaluated. A null result raises a
 *          NullPointerException immediately (before the functional interface
 *          method is invoked), and the receiver value is captured at creation
 *          time and not re-evaluated on later invocations.
 * @run main MethodReferenceEvaluationTiming
 */

import java.util.function.Supplier;

public class MethodReferenceEvaluationTiming {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int evaluations;
    static String fetch() {
        evaluations++;
        return "abc";
    }

    public static void main(String[] args) {
        // receiver is captured when the method reference is created
        String s = "a";
        Supplier<Integer> f = s::length;
        s = "bbb";
        check(f.get() == 1, "receiver captured at creation, not re-evaluated");

        // subexpression is evaluated exactly once, at creation time
        evaluations = 0;
        Supplier<Integer> g = fetch()::length;
        check(evaluations == 1, "subexpression evaluated immediately once");
        g.get();
        g.get();
        check(evaluations == 1, "subexpression not re-evaluated on invocation");

        // null receiver throws NPE at evaluation of the method reference
        String n = null;
        boolean npe = false;
        Supplier<Integer> h = null;
        try {
            h = n::length;
        } catch (NullPointerException e) {
            npe = true;
        }
        check(npe, "null ExpressionName raises NPE immediately");
        check(h == null, "no method reference object produced");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
