/*
 * @test
 * @summary JLS 17.2.1: a thread that holds the monitor n times and calls wait
 *          performs n unlock actions, allowing another thread to acquire the
 *          monitor; after resumption it performs n lock actions again before
 *          returning from wait.
 * @run main WaitReentrantUnlockRelock
 */

import java.util.concurrent.CountDownLatch;

public class WaitReentrantUnlockRelock {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final Object lock = new Object();

    public static void main(String[] args) throws Exception {
        final CountDownLatch helperEntered = new CountDownLatch(1);
        Thread helper = new Thread(() -> {
            synchronized (lock) {
                helperEntered.countDown();
                lock.notify();
            }
        });
        helper.setDaemon(true);

        synchronized (lock) {
            synchronized (lock) {
                helper.start();
                lock.wait();   // releases both lock actions on lock
            }
            check(helperEntered.getCount() == 0,
                    "helper acquired the monitor while the waiter held it twice");
            check(Thread.holdsLock(lock), "waiter still holds the outer lock after wait");
        }
        helper.join(5000);
        check(!helper.isAlive(), "helper terminated");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
