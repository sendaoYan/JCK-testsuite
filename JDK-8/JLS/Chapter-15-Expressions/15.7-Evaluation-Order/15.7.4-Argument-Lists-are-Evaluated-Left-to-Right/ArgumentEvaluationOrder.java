/*
 * @test
 * @summary JLS 15.7.4 (Java SE 8): argument expressions are evaluated
 *          left-to-right, each fully before any part of the one to its right;
 *          if an argument completes abruptly, arguments to its right are not
 *          evaluated (Examples 15.7.4-1 and 15.7.4-2).
 * @run main ArgumentEvaluationOrder
 */

public class ArgumentEvaluationOrder {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int id;

    static int test(int a, int b, int c) { return a + b + c; }

    static int oops() throws Exception { throw new Exception("oops"); }

    static String print3(String a, String b, String c) { return a + b + c; }

    public static void main(String[] args) {
        // Example 15.7.4-1
        String s = "going, ";
        check("going, going, gone".equals(print3(s, s, s = "gone")),
                "arguments evaluated left to right: going, going, gone");

        // Example 15.7.4-2
        try {
            test(id = 1, oops(), id = 3);
            check(false, "oops() unexpectedly returned");
        } catch (Exception e) {
            check("oops".equals(e.getMessage()), "abrupt argument exception propagates");
        }
        check(id == 1, "argument to the right of the abrupt argument was not evaluated");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
