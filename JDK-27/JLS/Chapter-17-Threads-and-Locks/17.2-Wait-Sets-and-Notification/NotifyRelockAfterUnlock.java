/*
 * @test
 * @summary JLS 17.2.2: a thread notified from a wait set cannot resume from
 *          wait until the notifying thread fully unlocks the monitor.
 * @run main NotifyRelockAfterUnlock
 */

import java.util.concurrent.CountDownLatch;

public class NotifyRelockAfterUnlock {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        final Object lock = new Object();
        final CountDownLatch ready = new CountDownLatch(1);
        final boolean[] woken = new boolean[1];
        Thread waiter = new Thread(() -> {
            synchronized (lock) {
                ready.countDown();
                try {
                    lock.wait();
                } catch (InterruptedException e) {
                    throw new AssertionError("unexpected interrupt", e);
                }
                woken[0] = true;
            }
        });
        waiter.setDaemon(true);
        waiter.start();
        ready.await();
        // Acquiring the monitor blocks until the waiter has called wait() and
        // released it, so the notify below cannot be lost.
        synchronized (lock) {
            lock.notify();
            check(!woken[0], "notified waiter resumed before the notifier unlocked the monitor");
            Thread.sleep(100);
            check(!woken[0], "notified waiter resumed while the notifier still held the monitor");
        }
        waiter.join(5000);
        check(!waiter.isAlive(), "waiter terminated");
        check(woken[0], "waiter resumed after the notifier unlocked the monitor");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
