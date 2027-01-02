/*
 * @test
 * @summary JLS 17.3 (Java SE 8): Thread.yield is only a scheduling hint; it
 *          returns normally, preserves the thread's interrupt status, and has
 *          no synchronization semantics (it does not release held monitors).
 * @run main YieldHints
 */

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;

public class YieldHints {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        // yield() must not clear or alter the current thread's interrupt status.
        Thread.currentThread().interrupt();
        for (int i = 0; i < 1000; i++) {
            Thread.yield();
        }
        check(Thread.interrupted(), "yield() preserves the thread's interrupt status");

        // yield() inside a synchronized block must not release the monitor.
        final Object lock = new Object();
        final CountDownLatch aboutToLock = new CountDownLatch(1);
        final AtomicBoolean acquired = new AtomicBoolean(false);
        Thread other = new Thread(() -> {
            try {
                aboutToLock.await();
            } catch (InterruptedException e) {
                throw new AssertionError(e);
            }
            synchronized (lock) {
                acquired.set(true);
            }
        });
        other.start();

        synchronized (lock) {
            aboutToLock.countDown();
            for (int i = 0; i < 1000; i++) {
                Thread.yield();
            }
            Thread.sleep(100);
            check(!acquired.get(), "yield() does not release a held monitor");
        }

        other.join(5000);
        check(!other.isAlive(), "other thread finished after monitor release");
        check(acquired.get(), "other thread acquired the monitor after release");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
