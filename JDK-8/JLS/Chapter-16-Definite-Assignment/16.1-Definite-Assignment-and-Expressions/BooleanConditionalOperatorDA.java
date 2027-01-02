/*
 * @test
 * @summary JLS 16.1.5 (Java SE 8): for a boolean-valued conditional expression
 *          a ? b : c, V is [un]assigned after the expression when true iff it
 *          is [un]assigned after both b when true and c when true (and
 *          symmetrically when false); a variable assigned in both arms is
 *          definitely assigned after the expression.
 * @run main BooleanConditionalOperatorDA
 */

public class BooleanConditionalOperatorDA {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static boolean run(boolean flag, int[] seen) {
        int x;
        boolean r = flag ? ((x = 1) == 1) : ((x = 2) == 2);
        seen[0] = x;
        return r;
    }

    public static void main(String[] args) {
        int[] seen = new int[1];
        check(run(true, seen) && seen[0] == 1, "then-arm assigns x when flag is true");
        check(run(false, seen) && seen[0] == 2, "else-arm assigns x when flag is false");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
