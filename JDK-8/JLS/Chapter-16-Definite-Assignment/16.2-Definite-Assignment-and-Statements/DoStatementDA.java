/*
 * @test
 * @summary JLS 16.2.11 (Java SE 8): after a do statement V is definitely
 *          assigned iff V is definitely assigned after the condition when
 *          false and before every break targeting the do; before the body V
 *          is definitely assigned iff it is definitely assigned before the do
 *          statement, so a variable assigned in the body is definitely
 *          assigned after the do-while.
 * @run main DoStatementDA
 */

public class DoStatementDA {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int run(boolean c) {
        int x;
        do { x = 1; } while (c);
        return x;
    }

    public static void main(String[] args) {
        check(run(false) == 1, "body runs once and assigns x before condition false");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
