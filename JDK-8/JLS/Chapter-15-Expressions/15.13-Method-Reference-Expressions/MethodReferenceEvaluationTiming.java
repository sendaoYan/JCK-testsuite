/*
 * @test
 * @summary JLS 15.13.3 (Java SE 8): when a method reference begins with an
 *          ExpressionName or Primary, that subexpression is evaluated once
 *          when the method reference expression is evaluated; a null result
 *          raises NullPointerException immediately; the result is stored and
 *          used as the target reference for every later invocation.
 * @run main MethodReferenceEvaluationTiming
 */

import java.util.function.Supplier;

public class MethodReferenceEvaluationTiming {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        String s = null;
        boolean caught = false;
        try {
            Supplier<Integer> p = s::length;
            check(p.get() == 0, "null target unexpectedly produced: " + p.get());
        } catch (NullPointerException e) {
            caught = true;
        }
        check(caught, "null Primary raises NullPointerException when the method reference is evaluated");

        String n = null;
        caught = false;
        try {
            Supplier<Integer> p = n::length;
            check(p.get() == 0, "null ExpressionName unexpectedly produced: " + p.get());
        } catch (NullPointerException e) {
            caught = true;
        }
        check(caught, "null ExpressionName raises NullPointerException immediately");

        final StringBuilder log = new StringBuilder();
        String r = "abc";
        Supplier<Integer> q = (log.append("E") == null ? r : r)::length;
        check(q.get() == 3, "first invocation uses the stored target");
        check(q.get() == 3, "second invocation uses the stored target");
        check(log.toString().equals("E"), "subexpression evaluated exactly once: " + log);

        final StringBuilder log2 = new StringBuilder();
        String[] holder = {"ab"};
        Supplier<Integer> w = (log2.append("E") == null ? holder[0] : holder[0])::length;
        holder[0] = "xyz";
        check(w.get() == 2, "stored target is the value at evaluation time, not re-read");
        check(log2.toString().equals("E"), "subexpression evaluated once: " + log2);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
