/*
 * @test
 * @summary JLS 16.1.6 (Java SE 8): after a non-boolean conditional expression
 *          a ? b : c, V is definitely assigned iff V is definitely assigned
 *          after both b and c.
 * @run main ConditionalOperatorDA
 */

public class ConditionalOperatorDA {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        boolean flag = true;
        int x;
        int r = flag ? (x = 1) : (x = 2);
        check(r == 1 && x == 1, "x assigned in both arms of non-boolean ?:");

        flag = false;
        int y;
        int s = flag ? (y = 3) : (y = 4);
        check(s == 4 && y == 4, "y assigned in both arms of non-boolean ?:");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
