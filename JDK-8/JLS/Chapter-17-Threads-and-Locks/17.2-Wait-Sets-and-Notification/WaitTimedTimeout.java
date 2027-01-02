/*
 * @test
 * @summary JLS 17.2.1 (Java SE 8): a timed wait returns after at least the
 *          specified timeout elapses even if no notification occurs.
 * @run main WaitTimedTimeout
 */

public class WaitTimedTimeout {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final Object m = new Object();

    public static void main(String[] args) throws Exception {
        final boolean[] returned = {false};
        final long[] elapsed = {0};
        Thread t = new Thread(() -> {
            synchronized (m) {
                long start = System.nanoTime();
                try {
                    m.wait(200);
                } catch (InterruptedException e) {
                    throw new AssertionError("unexpected interrupt");
                }
                elapsed[0] = (System.nanoTime() - start) / 1_000_000L;
                returned[0] = true;
            }
        });
        t.start();
        t.join(5000);
        check(!t.isAlive() && returned[0], "timed wait returned without notification");
        check(elapsed[0] >= 190, "timed wait waited at least ~200ms, was " + elapsed[0]);
        System.out.println("PASS (" + passed + " assertions)");
    }
}
