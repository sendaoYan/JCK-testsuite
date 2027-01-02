/*
 * @test
 * @summary JLS 17.2.3 (Java SE 8): Thread.interrupt sets the target's
 *          interruption status; Thread.isInterrupted observes it without
 *          clearing it; Thread.interrupted observes and clears the current
 *          thread's own status.
 * @run main InterruptStatusSemantics
 */

public class InterruptStatusSemantics {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        final boolean[] stop = {false};
        Thread t = new Thread(() -> { while (!stop[0]) Thread.yield(); });
        t.start();
        t.interrupt();
        check(t.isInterrupted(), "interrupt sets status (first observation)");
        check(t.isInterrupted(), "isInterrupted does not clear status (second observation)");
        stop[0] = true;
        t.join(5000);
        check(!t.isAlive(), "worker terminated");

        Thread.currentThread().interrupt();
        check(Thread.currentThread().isInterrupted(), "current thread interrupt status set");
        check(Thread.interrupted(), "Thread.interrupted observes true");
        check(!Thread.interrupted(), "Thread.interrupted cleared the status");
        check(!Thread.currentThread().isInterrupted(), "status is false after clearing");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
