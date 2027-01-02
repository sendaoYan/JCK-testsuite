/*
 * @test
 * @summary JLS 17.2.1: wait(0) and wait(0, 0) are equivalent to wait(): they
 *          wait until notified instead of returning immediately.
 * @run main WaitZeroTimeout
 */

import java.util.concurrent.CountDownLatch;

public class WaitZeroTimeout {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        for (int form = 0; form < 2; form++) {
            final int f = form;
            final Object lock = new Object();
            final CountDownLatch ready = new CountDownLatch(1);
            final boolean[] returned = new boolean[1];
            Thread waiter = new Thread(() -> {
                synchronized (lock) {
                    ready.countDown();
                    try {
                        if (f == 0) {
                            lock.wait(0);
                        } else {
                            lock.wait(0, 0);
                        }
                    } catch (InterruptedException e) {
                        throw new AssertionError("unexpected interrupt", e);
                    }
                    returned[0] = true;
                }
            });
            waiter.setDaemon(true);
            waiter.start();
            ready.await();
            // The waiter holds the monitor from countDown() until it enters
            // wait(); acquiring the monitor therefore proves it is waiting.
            synchronized (lock) {
                String what = (f == 0) ? "wait(0)" : "wait(0, 0)";
                check(!returned[0], what + " returned without a notification");
                Thread.sleep(100);
                check(!returned[0], what + " must be equivalent to wait()");
                lock.notify();
            }
            waiter.join(5000);
            check(!waiter.isAlive(), "waiter terminated");
            check(returned[0], "waiter returned after notify");
        }
        System.out.println("PASS (" + passed + " assertions)");
    }
}
