/*
 * @test
 * @summary JLS 17.2.4: a thread that is both notified and interrupted while
 *          waiting either returns normally from wait with its interrupt status
 *          still pending, or throws InterruptedException with the status
 *          cleared; it may never return normally with the status cleared.
 *          Notifications are not lost because of interrupts: if a notify or
 *          notifyAll is performed on a wait set, either at least one waiter
 *          returns normally or all waiters exit wait by throwing
 *          InterruptedException. A thread that is interrupted without any
 *          notification throws InterruptedException with the status cleared.
 * @run main WaitNotifyInterruptInteraction
 */

import java.util.concurrent.CountDownLatch;

public class WaitNotifyInterruptInteraction {
    static final int WAITERS = 4;
    static final int ROUNDS = 300;
    static final Object lock = new Object();

    static int checks = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        checks++;
    }

    public static void main(String[] args) throws Exception {
        for (int round = 0; round < ROUNDS; round++) {
            final int mode = round % 3;
            final boolean[] wasInterrupted = new boolean[WAITERS];
            final boolean[] normalReturn = new boolean[WAITERS];
            final boolean[] threw = new boolean[WAITERS];
            final boolean[] statusAfter = new boolean[WAITERS];
            final CountDownLatch ready = new CountDownLatch(WAITERS);
            final Thread[] threads = new Thread[WAITERS];
            for (int i = 0; i < WAITERS; i++) {
                final int id = i;
                threads[i] = new Thread(() -> {
                    synchronized (lock) {
                        ready.countDown();
                        try {
                            lock.wait();
                            normalReturn[id] = true;
                        } catch (InterruptedException e) {
                            threw[id] = true;
                        }
                        statusAfter[id] = Thread.currentThread().isInterrupted();
                    }
                });
                threads[i].setDaemon(true);
                threads[i].start();
            }
            ready.await();
            // Acquiring the monitor proves every waiter has called wait() and
            // released it, so all WAITERS threads are in the wait set.
            synchronized (lock) {
                switch (mode) {
                    case 0:
                        // notify first, then interrupt every waiter: the
                        // notified thread is both notified and interrupted.
                        lock.notify();
                        for (Thread t : threads) t.interrupt();
                        for (int i = 0; i < WAITERS; i++) wasInterrupted[i] = true;
                        break;
                    case 1:
                        // interrupt every waiter, then notifyAll: every waiter
                        // is both notified and interrupted while waiting (the
                        // spec lets the thread order the two events either way).
                        for (Thread t : threads) t.interrupt();
                        for (int i = 0; i < WAITERS; i++) wasInterrupted[i] = true;
                        lock.notifyAll();
                        break;
                    default:
                        // interrupt every waiter, no notification
                        for (Thread t : threads) t.interrupt();
                        for (int i = 0; i < WAITERS; i++) wasInterrupted[i] = true;
                        break;
                }
            }
            for (Thread t : threads) {
                t.join(5000);
                check(!t.isAlive(), "round " + round + ": waiter did not terminate");
            }
            int normalCount = 0;
            int threwCount = 0;
            for (int i = 0; i < WAITERS; i++) {
                if (normalReturn[i]) {
                    normalCount++;
                    check(!threw[i], "round " + round + ": both normal return and IEE");
                    if (wasInterrupted[i]) {
                        check(statusAfter[i], "round " + round + " waiter " + i
                                + ": returned normally with interrupt status cleared");
                    }
                } else {
                    check(threw[i], "round " + round + " waiter " + i
                            + ": neither returned normally nor threw IEE");
                    threwCount++;
                    check(!statusAfter[i], "round " + round + " waiter " + i
                            + ": IEE thrown but interrupt status not cleared");
                }
            }
            if (mode == 0 || mode == 1) {
                // A notify/notifyAll was performed on the wait set of all
                // WAITERS threads; either at least one returns normally or all
                // exit via IEE. Notifications are not lost.
                check(normalCount >= 1 || threwCount == WAITERS,
                        "round " + round + ": notification lost (normal=" + normalCount
                                + ", threw=" + threwCount + ")");
            } else {
                // No notification was performed: every interrupted waiter must
                // exit wait by throwing InterruptedException.
                check(threwCount == WAITERS,
                        "round " + round + ": all interrupted waiters must throw IEE");
            }
        }
        System.out.println("PASS (" + checks + " assertions)");
    }
}
