/*
 * @test
 * @summary JLS 15.12.4.5 (Java SE 8): "If the method m is synchronized, then
 *          an object must be locked before the transfer of control. ... If
 *          there is a target reference, then the target object must be
 *          locked; otherwise the Class object for class S ... must be
 *          locked"; the lock is released when the body completes normally or
 *          abruptly.
 * @run main SynchronizedMethodLocksTarget
 */

public class SynchronizedMethodLocksTarget {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class Sync {
        synchronized boolean instanceMethod() {
            return Thread.holdsLock(this);
        }
        static synchronized boolean staticMethod() {
            return Thread.holdsLock(Sync.class);
        }
        synchronized void throwing() {
            if (!Thread.holdsLock(this)) throw new AssertionError("lock not held");
            throw new IllegalStateException("boom");
        }
        boolean plain() {
            return Thread.holdsLock(this);
        }
    }

    public static void main(String[] args) {
        Sync s = new Sync();
        check(s.instanceMethod(), "synchronized instance method holds the lock on this");
        check(!s.plain(), "non-synchronized method does not hold the lock");
        check(Sync.staticMethod(), "synchronized static method holds the lock on the Class object");

        try {
            s.throwing();
            check(false, "throwing() unexpectedly returned");
        } catch (IllegalStateException e) {
            check("boom".equals(e.getMessage()), "exception propagates");
        }
        check(!Thread.holdsLock(s), "lock released after abrupt completion of a synchronized method");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
