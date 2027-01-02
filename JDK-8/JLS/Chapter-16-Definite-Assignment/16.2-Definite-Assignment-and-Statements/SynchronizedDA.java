/*
 * @test
 * @summary JLS 16.2.14 (Java SE 8): V is definitely assigned after
 *          synchronized (e) S iff it is definitely assigned after S; before S
 *          V is [un]assigned iff it is [un]assigned after e.
 * @run main SynchronizedDA
 */

public class SynchronizedDA {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int run() {
        int x;
        synchronized (SynchronizedDA.class) {
            x = 1;
        }
        return x;
    }

    public static void main(String[] args) {
        check(run() == 1, "assignment in synchronized body is visible after the statement");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
