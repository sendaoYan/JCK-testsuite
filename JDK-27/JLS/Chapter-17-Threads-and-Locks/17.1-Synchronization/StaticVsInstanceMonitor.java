/*
 * @test
 * @summary JLS 17.1: a static synchronized method locks the monitor of the
 *          Class object, while an instance synchronized method locks the
 *          monitor of the instance (this); holding the Class monitor does not
 *          block a thread acquiring an instance's monitor, and holding one
 *          instance's monitor does not block another instance.
 * @run main StaticVsInstanceMonitor
 */

import java.util.concurrent.CountDownLatch;

public class StaticVsInstanceMonitor {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final CountDownLatch inStatic = new CountDownLatch(1);
    static final CountDownLatch releaseStatic = new CountDownLatch(1);

    static synchronized void holdClassMonitor() throws InterruptedException {
        inStatic.countDown();
        releaseStatic.await();
    }

    synchronized void instanceMethod() {
    }

    public static void main(String[] args) throws Exception {
        Thread staticHolder = new Thread(() -> {
            try {
                holdClassMonitor();
            } catch (InterruptedException e) {
                throw new AssertionError("unexpected interrupt", e);
            }
        });
        staticHolder.setDaemon(true);
        staticHolder.start();
        inStatic.await();

        // The static synchronized method holds the Class monitor; the instance
        // synchronized method locks 'this', a different monitor.
        final StaticVsInstanceMonitor obj = new StaticVsInstanceMonitor();
        final boolean[] entered = new boolean[1];
        Thread instanceCaller = new Thread(() -> {
            obj.instanceMethod();
            entered[0] = true;
        });
        instanceCaller.setDaemon(true);
        instanceCaller.start();
        instanceCaller.join(2000);
        check(!instanceCaller.isAlive(),
                "instance synchronized method blocked while the Class monitor was held");
        check(entered[0], "instance synchronized method completed");

        // An instance synchronized method locks that instance only: a second
        // instance is not blocked while the first instance's monitor is held.
        final StaticVsInstanceMonitor other = new StaticVsInstanceMonitor();
        final CountDownLatch firstHeld = new CountDownLatch(1);
        final CountDownLatch releaseFirst = new CountDownLatch(1);
        Thread first = new Thread(() -> {
            synchronized (obj) {
                firstHeld.countDown();
                try {
                    releaseFirst.await();
                } catch (InterruptedException e) {
                    throw new AssertionError("unexpected interrupt", e);
                }
            }
        });
        first.setDaemon(true);
        first.start();
        firstHeld.await();

        final boolean[] otherEntered = new boolean[1];
        Thread second = new Thread(() -> {
            other.instanceMethod();
            otherEntered[0] = true;
        });
        second.setDaemon(true);
        second.start();
        second.join(2000);
        check(!second.isAlive(), "second instance blocked by the first instance's monitor");
        check(otherEntered[0], "second instance's synchronized method completed");

        releaseFirst.countDown();
        releaseStatic.countDown();
        first.join(5000);
        staticHolder.join(5000);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
