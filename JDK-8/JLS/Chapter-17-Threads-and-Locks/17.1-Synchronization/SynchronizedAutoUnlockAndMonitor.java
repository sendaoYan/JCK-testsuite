/*
 * @test
 * @summary JLS 17.1 (Java SE 8): a synchronized statement or method
 *          automatically unlocks the monitor when its body completes
 *          abruptly; an instance synchronized method and synchronized(this)
 *          acquire the same monitor, and a static synchronized method and
 *          synchronized(C.class) acquire the same monitor.
 * @run main SynchronizedAutoUnlockAndMonitor
 */

public class SynchronizedAutoUnlockAndMonitor {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    synchronized void instSleep() throws InterruptedException { Thread.sleep(400); }
    static synchronized void staticSleep() throws InterruptedException { Thread.sleep(400); }

    public static void main(String[] args) throws Exception {
        final Object m = new Object();
        Thread a = new Thread(() -> {
            synchronized (m) {
                try {
                    throw new RuntimeException("boom");
                } catch (RuntimeException e) {
                    // swallowed: monitor must still be released on abrupt exit
                }
            }
        });
        a.start();
        a.join();
        final boolean[] entered = {false};
        Thread b = new Thread(() -> { synchronized (m) { entered[0] = true; } });
        b.start();
        b.join(1000);
        check(!b.isAlive() && entered[0], "synchronized block unlocked on abrupt completion");

        final SynchronizedAutoUnlockAndMonitor self = new SynchronizedAutoUnlockAndMonitor();
        Thread t1 = new Thread(() -> {
            try { self.instSleep(); } catch (InterruptedException e) { throw new AssertionError(e); }
        });
        t1.start();
        while (t1.getState() != Thread.State.TIMED_WAITING) Thread.yield();
        final boolean[] instBlock = {false};
        Thread t2 = new Thread(() -> { synchronized (self) { instBlock[0] = true; } });
        t2.start();
        Thread.sleep(100);
        check(!instBlock[0], "synchronized(this) blocks during synchronized instance method");
        t1.join(5000);
        t2.join(5000);
        check(instBlock[0], "synchronized(this) enters after method returns");

        Thread t3 = new Thread(() -> {
            try { staticSleep(); } catch (InterruptedException e) { throw new AssertionError(e); }
        });
        t3.start();
        while (t3.getState() != Thread.State.TIMED_WAITING) Thread.yield();
        final boolean[] staticBlock = {false};
        Thread t4 = new Thread(() -> { synchronized (SynchronizedAutoUnlockAndMonitor.class) { staticBlock[0] = true; } });
        t4.start();
        Thread.sleep(100);
        check(!staticBlock[0], "synchronized(C.class) blocks during static synchronized method");
        t3.join(5000);
        t4.join(5000);
        check(staticBlock[0], "synchronized(C.class) enters after method returns");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
