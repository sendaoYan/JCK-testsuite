/*
 * @test
 * @summary JLS 17.2.2 (Java SE 8): after notify, the awakened thread's lock
 *          action cannot succeed until the notifying thread fully unlocks
 *          the monitor; while the notifier still holds the monitor the
 *          waiter is BLOCKED, not running.  notify/notifyAll on an object
 *          with an empty wait set is a no-op.
 * @run main NotifyRequiresUnlock
 */

public class NotifyRequiresUnlock {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final Object m = new Object();

    public static void main(String[] args) throws Exception {
        final boolean[] returned = {false};
        final long[] returnTime = {0};
        Thread w = new Thread(() -> {
            synchronized (m) {
                try {
                    m.wait();
                } catch (InterruptedException e) {
                    throw new AssertionError("unexpected interrupt");
                }
                returnTime[0] = System.nanoTime();
                returned[0] = true;
            }
        });
        w.start();
        while (w.getState() != Thread.State.WAITING) Thread.yield();

        long notifyTime;
        synchronized (m) {
            m.notify();
            notifyTime = System.nanoTime();
            long deadline = System.nanoTime() + 500_000_000L;
            while (w.getState() == Thread.State.WAITING && System.nanoTime() < deadline) {
                Thread.yield();
            }
            check(w.getState() == Thread.State.BLOCKED,
                    "waiter is BLOCKED while notifier holds monitor, was " + w.getState());
            check(!returned[0], "waiter cannot return while notifier holds monitor");
        }
        w.join(5000);
        check(!w.isAlive() && returned[0], "waiter resumes after notifier unlocks");
        check(returnTime[0] >= notifyTime, "waiter returned after notify");

        Object fresh = new Object();
        synchronized (fresh) {
            fresh.notify();
            fresh.notifyAll();
            passed += 2;
        }
        System.out.println("PASS (" + passed + " assertions)");
    }
}
