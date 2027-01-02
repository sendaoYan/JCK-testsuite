/*
 * @test
 * @summary JLS 15.7.1 (Java SE 8): the left-hand operand of a binary operator
 *          is fully evaluated before any part of the right-hand operand; for a
 *          compound assignment this includes remembering the variable and
 *          fetching and saving its value; if evaluation of the left-hand
 *          operand completes abruptly, no part of the right-hand operand is
 *          evaluated.
 * @run main LeftHandOperandEvaluatedFirst
 */

public class LeftHandOperandEvaluatedFirst {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int forgetIt() throws Exception {
        throw new Exception("I'm outta here!");
    }

    public static void main(String[] args) {
        // Example 15.7.1-1: left-hand operand is evaluated first
        int i = 2;
        int j = (i = 3) * i;
        check(j == 9, "(i=3)*i must be 9, not 6");

        // Example 15.7.1-2: implicit left-hand operand of a compound assignment
        int a = 9;
        a += (a = 3);
        check(a == 12, "a += (a = 3) must yield 12, not 6");
        int b = 9;
        b = b + (b = 3);
        check(b == 12, "b = b + (b = 3) must yield 12, not 6");

        // Example 15.7.1-3: abrupt completion of the left-hand operand
        int k = 1;
        boolean caught = false;
        try {
            int r = forgetIt() / (k = 2);
            check(r == 0, "forgetIt() unexpectedly returned");
        } catch (Exception e) {
            caught = "I'm outta here!".equals(e.getMessage());
        }
        check(caught, "exception thrown by the left-hand operand is propagated");
        check(k == 1, "right-hand operand must not be evaluated after an abrupt left-hand evaluation");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
