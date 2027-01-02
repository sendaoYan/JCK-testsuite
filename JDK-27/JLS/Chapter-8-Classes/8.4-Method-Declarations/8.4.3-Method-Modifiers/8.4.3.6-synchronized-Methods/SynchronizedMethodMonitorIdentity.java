/*
 * @test
 * @summary JLS 8.4.3.6: a synchronized instance method uses the monitor of
 *          this, a synchronized static method uses the monitor of the Class
 *          object, both are the same monitors used by synchronized statements,
 *          and synchronized methods of two different instances can execute
 *          concurrently.
 * @run main SynchronizedMethodMonitorIdentity
 */
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

public class SynchronizedMethodMonitorIdentity {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    static final CountDownLatch instanceEntered = new CountDownLatch(1);
    static final CountDownLatch instanceRelease = new CountDownLatch(1);
    static final CountDownLatch classEntered = new CountDownLatch(1);
    static final CountDownLatch classRelease = new CountDownLatch(1);
    static final CountDownLatch bothInstances = new CountDownLatch(2);

    synchronized void instanceHold() {
        check(Thread.holdsLock(this), "instance synchronized method holds this monitor");
        instanceEntered.countDown();
        await(instanceRelease, "instanceHold release");
    }

    static synchronized void staticHold() {
        check(Thread.holdsLock(SynchronizedMethodMonitorIdentity.class),
              "static synchronized method holds Class monitor");
        classEntered.countDown();
        await(classRelease, "staticHold release");
    }

    synchronized void rendezvous() {
        bothInstances.countDown();
        await(bothInstances, "both instances entered synchronized methods concurrently");
    }

    static void await(CountDownLatch latch, String what) {
        try {
            if (!latch.await(10, TimeUnit.SECONDS))
                throw new AssertionError("timed out waiting for " + what);
        } catch (InterruptedException e) {
            throw new AssertionError("interrupted waiting for " + what, e);
        }
    }

    static void join(Thread t, String what) {
        try {
            t.join(10_000);
        } catch (InterruptedException e) {
            throw new AssertionError("interrupted joining " + what, e);
        }
        if (t.isAlive()) {
            t.interrupt();
            throw new AssertionError("thread still alive: " + what);
        }
    }

    static void waitForState(Thread t, Thread.State state, String what) {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (t.getState() != state) {
            if (System.nanoTime() > deadline)
                throw new AssertionError(what + " did not reach " + state + ", was " + t.getState());
            Thread.onSpinWait();
        }
    }

    public static void main(String[] args) throws Exception {
        final SynchronizedMethodMonitorIdentity obj = new SynchronizedMethodMonitorIdentity();
        AtomicReference<Throwable> error = new AtomicReference<>();

        // Instance synchronized method holds this; another thread's
        // synchronized (obj) statement must block on the same monitor.
        Thread t1 = new Thread(() -> {
            try { obj.instanceHold(); } catch (Throwable e) { error.compareAndSet(null, e); }
        }, "instance-holder");
        t1.start();
        await(instanceEntered, "instanceHold entry");

        final CountDownLatch blockAcquired = new CountDownLatch(1);
        Thread t2 = new Thread(() -> {
            synchronized (obj) { blockAcquired.countDown(); }
        }, "instance-blocker");
        t2.start();
        waitForState(t2, Thread.State.BLOCKED, "instance-blocker");
        check(blockAcquired.getCount() == 1, "synchronized(obj) blocked while instance method holds this");
        instanceRelease.countDown();
        join(t1, "instance-holder");
        join(t2, "instance-blocker");
        check(blockAcquired.getCount() == 0, "synchronized(obj) acquired after release");
        check(error.get() == null, "instance holder error: " + error.get());

        // Static synchronized method holds X.class; another thread's
        // synchronized (X.class) statement must block on the same monitor.
        Thread t3 = new Thread(() -> {
            try { staticHold(); } catch (Throwable e) { error.compareAndSet(null, e); }
        }, "class-holder");
        t3.start();
        await(classEntered, "staticHold entry");

        final CountDownLatch classBlockAcquired = new CountDownLatch(1);
        Thread t4 = new Thread(() -> {
            synchronized (SynchronizedMethodMonitorIdentity.class) { classBlockAcquired.countDown(); }
        }, "class-blocker");
        t4.start();
        waitForState(t4, Thread.State.BLOCKED, "class-blocker");
        check(classBlockAcquired.getCount() == 1, "synchronized(X.class) blocked while static method holds Class monitor");
        classRelease.countDown();
        join(t3, "class-holder");
        join(t4, "class-blocker");
        check(classBlockAcquired.getCount() == 0, "synchronized(X.class) acquired after release");
        check(error.get() == null, "class holder error: " + error.get());

        // Synchronized methods of two different instances use different
        // monitors and can run concurrently.
        final SynchronizedMethodMonitorIdentity a = new SynchronizedMethodMonitorIdentity();
        final SynchronizedMethodMonitorIdentity b = new SynchronizedMethodMonitorIdentity();
        Thread ta = new Thread(() -> { try { a.rendezvous(); } catch (Throwable e) { error.compareAndSet(null, e); } });
        Thread tb = new Thread(() -> { try { b.rendezvous(); } catch (Throwable e) { error.compareAndSet(null, e); } });
        ta.start();
        tb.start();
        join(ta, "instance A");
        join(tb, "instance B");
        check(error.get() == null, "different instances error: " + error.get());
        check(bothInstances.getCount() == 0, "both instances ran concurrently");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
