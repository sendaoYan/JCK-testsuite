/*
 * @test
 * @summary JLS 16.2.13 (Java SE 8): in a return statement with an expression
 *          e (or throw e), V is [un]assigned before e iff it is [un]assigned
 *          before the return (throw) statement; a return that does not read
 *          an unassigned variable does not prevent a later assignment on the
 *          other path.
 * @run main ReturnAndThrowDA
 */

public class ReturnAndThrowDA {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int run(boolean c) {
        int x;
        if (c) { return 0; }
        x = 1;
        return x;
    }

    public static void main(String[] args) {
        check(run(true) == 0, "early return path does not need x");
        check(run(false) == 1, "fall-through path assigns and returns x");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
