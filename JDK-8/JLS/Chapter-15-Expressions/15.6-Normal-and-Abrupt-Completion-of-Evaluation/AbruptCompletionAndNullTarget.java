/*
 * @test
 * @summary JLS 15.6 (Java SE 8): run-time exceptions from predefined
 *          operators complete evaluation abruptly -- a null array reference,
 *          field access or instance method target throws NullPointerException,
 *          and an abrupt subexpression prevents evaluation of later operands.
 * @run main AbruptCompletionAndNullTarget
 */

public class AbruptCompletionAndNullTarget {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class S {
        int x;
        void m() { }
    }

    static int laterCalls;

    static int later() {
        laterCalls++;
        return 1;
    }

    public static void main(String[] args) {
        int[] arr = null;
        try {
            int i = arr[0];
            check(false, "null array access unexpectedly yielded " + i);
        } catch (NullPointerException e) {
            passed++;
        }

        S s = null;
        try {
            int v = s.x;
            check(false, "null field read unexpectedly yielded " + v);
        } catch (NullPointerException e) {
            passed++;
        }
        try {
            s.x = 1;
            check(false, "null field write unexpectedly succeeded");
        } catch (NullPointerException e) {
            passed++;
        }
        try {
            String r = s.toString();
            check(false, "null instance method target unexpectedly yielded " + r);
        } catch (NullPointerException e) {
            passed++;
        }
        try {
            s.m();
            check(false, "null instance method target unexpectedly succeeded");
        } catch (NullPointerException e) {
            passed++;
        }

        int z = 0;
        try {
            int i = (1 / z) + later();
            check(false, "division unexpectedly yielded " + i);
        } catch (ArithmeticException e) {
            passed++;
        }
        check(laterCalls == 0, "right operand was not evaluated after abrupt left operand");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
