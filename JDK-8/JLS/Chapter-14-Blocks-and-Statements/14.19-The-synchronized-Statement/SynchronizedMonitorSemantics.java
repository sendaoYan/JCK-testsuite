/*
 * @test
 * @summary JLS 14.19 (Java SE 8): if the synchronized Expression evaluates to
 *          null a NullPointerException is thrown; the monitor is unlocked even
 *          if the block completes abruptly; synchronized statements use the
 *          same monitors as synchronized methods, so synchronized(this)
 *          excludes an instance synchronized method and synchronized(C.class)
 *          excludes a static synchronized method.
 * @run main SynchronizedMonitorSemantics
 */

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class SynchronizedMonitorSemantics {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    static final CountDownLatch staticEntered = new CountDownLatch(1);
    static final CountDownLatch staticRelease = new CountDownLatch(1);

    static synchronized void holdStaticMonitor() {
        staticEntered.countDown();
        try {
            staticRelease.await(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    static class Locked {
        final CountDownLatch entered = new CountDownLatch(1);
        final CountDownLatch release = new CountDownLatch(1);

        synchronized void holdMonitor() {
            entered.countDown();
            try {
                release.await(5, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    static Thread daemon(Runnable r) {
        Thread t = new Thread(r);
        t.setDaemon(true);
        return t;
    }

    public static void main(String[] args) throws Exception {
        // Null expression throws NullPointerException.
        Object o = null;
        boolean caught = false;
        try {
            synchronized (o) { }
        } catch (NullPointerException expected) {
            caught = true;
        }
        check(caught, "synchronized(null) throws NullPointerException");

        // Abrupt completion of the block still unlocks the monitor.
        final Object m = new Object();
        final CountDownLatch threw = new CountDownLatch(1);
        Thread abrupter = daemon(() -> {
            try {
                synchronized (m) {
                    threw.countDown();
                    throw new RuntimeException("boom");
                }
            } catch (RuntimeException expected) {
            }
        });
        abrupter.start();
        check(threw.await(2, TimeUnit.SECONDS), "abrupt thread entered monitor");
        abrupter.join(2000);
        check(!abrupter.isAlive(), "abrupt thread finished");

        final CountDownLatch afterAbrupt = new CountDownLatch(1);
        Thread reacquire = daemon(() -> {
            synchronized (m) {
                afterAbrupt.countDown();
            }
        });
        reacquire.start();
        check(afterAbrupt.await(2, TimeUnit.SECONDS),
                "monitor unlocked after block completes abruptly");
        reacquire.join(2000);

        // synchronized(this) shares the monitor with an instance synchronized method.
        final Locked locked = new Locked();
        Thread holder = daemon(locked::holdMonitor);
        holder.start();
        check(locked.entered.await(2, TimeUnit.SECONDS), "instance method acquired monitor");

        final CountDownLatch thisEntered = new CountDownLatch(1);
        final CountDownLatch thisStarted = new CountDownLatch(1);
        Thread thisWaiter = daemon(() -> {
            thisStarted.countDown();
            synchronized (locked) {
                thisEntered.countDown();
            }
        });
        thisWaiter.start();
        check(thisStarted.await(2, TimeUnit.SECONDS), "synchronized(this) thread started");
        check(!thisEntered.await(300, TimeUnit.MILLISECONDS),
                "synchronized(this) blocks while instance synchronized method holds lock");
        locked.release.countDown();
        check(thisEntered.await(2, TimeUnit.SECONDS),
                "synchronized(this) acquires monitor after instance method releases");
        holder.join(2000);
        thisWaiter.join(2000);

        // synchronized(C.class) shares the monitor with a static synchronized method.
        Thread staticHolder = daemon(SynchronizedMonitorSemantics::holdStaticMonitor);
        staticHolder.start();
        check(staticEntered.await(2, TimeUnit.SECONDS), "static method acquired monitor");

        final CountDownLatch classEntered = new CountDownLatch(1);
        final CountDownLatch classStarted = new CountDownLatch(1);
        Thread classWaiter = daemon(() -> {
            classStarted.countDown();
            synchronized (SynchronizedMonitorSemantics.class) {
                classEntered.countDown();
            }
        });
        classWaiter.start();
        check(classStarted.await(2, TimeUnit.SECONDS), "synchronized(C.class) thread started");
        check(!classEntered.await(300, TimeUnit.MILLISECONDS),
                "synchronized(C.class) blocks while static synchronized method holds lock");
        staticRelease.countDown();
        check(classEntered.await(2, TimeUnit.SECONDS),
                "synchronized(C.class) acquires monitor after static method releases");
        staticHolder.join(2000);
        classWaiter.join(2000);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
