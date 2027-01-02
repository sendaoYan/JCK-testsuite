/*
 * @test
 * @summary JLS 17.3: Thread.sleep suspends the current thread for at least the
 *          requested duration and does not release held monitors.
 * @run main SleepMillis
 */

import java.util.concurrent.CountDownLatch;

public class SleepMillis {
    public static void main(String[] args) throws Exception {
        long start = System.nanoTime();
        Thread.sleep(300);
        long elapsedMillis = (System.nanoTime() - start) / 1_000_000;
        // Thread.sleep guarantees >= requested, but the nanoTime->ms conversion
        // has clock-granularity + truncation slack (Windows can read 299ms for a
        // 300ms sleep). Allow a small tolerance so timing noise isn't a failure.
        if (elapsedMillis < 290)
            throw new AssertionError("slept only " + elapsedMillis + "ms, expected >= 300ms");

        // JLS 17.3: sleeping does not release held monitors. While the sleeper
        // holds the lock for 300ms, a contender must block until the sleeper
        // exits the synchronized block.
        final Object lock = new Object();
        final CountDownLatch holding = new CountDownLatch(1);
        final long[] sleptAt = new long[1];
        final long[] acquiredAt = new long[1];

        Thread sleeper = new Thread(() -> {
            synchronized (lock) {
                sleptAt[0] = System.nanoTime();
                holding.countDown();
                try {
                    Thread.sleep(300);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        });
        sleeper.start();
        holding.await();

        Thread contender = new Thread(() -> {
            synchronized (lock) {
                acquiredAt[0] = System.nanoTime();
            }
        });
        contender.start();

        sleeper.join(5000);
        contender.join(5000);
        if (sleeper.isAlive() || contender.isAlive())
            throw new AssertionError("thread did not finish");

        long waitedMillis = (acquiredAt[0] - sleptAt[0]) / 1_000_000;
        if (waitedMillis < 250)
            throw new AssertionError("contender acquired the monitor during sleep after "
                    + waitedMillis + "ms; sleep must not release held monitors");

        System.out.println("PASS");
    }
}
