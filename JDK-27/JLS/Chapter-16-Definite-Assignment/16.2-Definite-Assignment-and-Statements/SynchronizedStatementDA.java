/*
 * @test
 * @summary JLS 16.2.14: a variable is definitely assigned after
 *          synchronized (e) S iff it is definitely assigned after S.
 * @run main SynchronizedStatementDA
 */

public class SynchronizedStatementDA {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        final Object o = new Object();
        int x;
        synchronized (o) {
            x = 1;
        }
        check(x == 1, "x assigned in synchronized body is definitely assigned after the statement");

        int y;
        synchronized (new Object()) {
            y = 2;
            y = y + 1;
        }
        check(y == 3, "y assigned in synchronized body");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
