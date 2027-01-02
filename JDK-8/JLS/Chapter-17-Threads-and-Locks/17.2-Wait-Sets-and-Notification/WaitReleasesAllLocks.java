/*
 * @test
 * @summary JLS 17.2.1 (Java SE 8): a wait action performs n unlock actions
 *          on m (where n is the reentrant lock count), so another thread can
 *          acquire m while the waiter waits; on resumption the thread
 *          performs n lock actions, restoring all n locks.
 * @run main WaitReleasesAllLocks
 */

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class WaitReleasesAllLocks {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final Object m = new Object();

    public static void main(String[] args) throws Exception {
        final boolean[] waiting = {false};
        final boolean[] returned = {false};
        final boolean[] reentered = {false};
        final CountDownLatch hold = new CountDownLatch(1);

        Thread a = new Thread(() -> {
            synchronized (m) {              // lock #1
                synchronized (m) {          // lock #2 (reentrant)
                    waiting[0] = true;
                    try {
                        m.wait(5000);
                    } catch (InterruptedException e) {
                        throw new AssertionError("unexpected interrupt");
                    }
                    returned[0] = true;
                    synchronized (m) { reentered[0] = true; }
                }
                // After leaving one synchronized block the thread must still
                // hold the monitor if both locks were restored.
                try {
                    hold.await(5, TimeUnit.SECONDS);
                } catch (InterruptedException e) {
                    throw new AssertionError(e);
                }
            }
        });
        a.start();
        while (!waiting[0]) Thread.yield();
        Thread.sleep(50);

        // All n locks are released while waiting: main can enter m.
        synchronized (m) { }
        check(a.isAlive() && !returned[0], "waiter still waiting after main acquired monitor");

        synchronized (m) { m.notifyAll(); }
        while (!returned[0]) Thread.yield();

        final boolean[] bEntered = {false};
        Thread b = new Thread(() -> { synchronized (m) { bEntered[0] = true; } });
        b.start();
        Thread.sleep(150);
        check(!bEntered[0], "waiter holds the restored second lock after wait returns");

        hold.countDown();
        a.join(5000);
        b.join(5000);
        check(reentered[0], "reentering synchronized after wait does not block");
        check(bEntered[0], "monitor released after waiter exits both blocks");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
