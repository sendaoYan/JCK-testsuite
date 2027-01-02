/*
 * @test
 * @summary JLS 17.1: when the body of a synchronized statement completes
 *          abruptly (by throwing), an unlock action is still performed on the
 *          monitor, so another thread can acquire it.
 * @run main UnlockOnAbruptCompletion
 */

import java.util.concurrent.CountDownLatch;

public class UnlockOnAbruptCompletion {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        final Object lock = new Object();
        final CountDownLatch entered = new CountDownLatch(1);
        final boolean[] caught = new boolean[1];
        final long[] enteredAt = new long[1];
        final boolean[] acquired = new boolean[1];
        final long[] acquiredAt = new long[1];

        Thread thrower = new Thread(() -> {
            try {
                synchronized (lock) {
                    enteredAt[0] = System.nanoTime();
                    entered.countDown();
                    Thread.sleep(100);
                    throw new RuntimeException("boom");
                }
            } catch (RuntimeException e) {
                caught[0] = true;
            } catch (InterruptedException e) {
                throw new AssertionError("unexpected interrupt", e);
            }
        });
        thrower.setDaemon(true);
        thrower.start();
        entered.await();

        Thread contender = new Thread(() -> {
            synchronized (lock) {
                acquired[0] = true;
                acquiredAt[0] = System.nanoTime();
            }
        });
        contender.setDaemon(true);
        contender.start();

        thrower.join(5000);
        contender.join(5000);

        check(!thrower.isAlive(), "thrower terminated");
        check(!contender.isAlive(), "contender acquired the monitor after abrupt completion");
        check(caught[0], "RuntimeException caught");
        check(acquired[0], "contender entered the monitor");
        long waitedMillis = (acquiredAt[0] - enteredAt[0]) / 1_000_000;
        check(waitedMillis >= 90,
                "contender was blocked while the thrower held the monitor: " + waitedMillis + "ms");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
