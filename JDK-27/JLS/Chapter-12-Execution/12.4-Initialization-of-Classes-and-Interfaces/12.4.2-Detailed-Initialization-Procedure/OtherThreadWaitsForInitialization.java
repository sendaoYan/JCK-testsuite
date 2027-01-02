/*
 * @test
 * @summary JLS 12.4.2 (step 2): if a class is being initialized by another
 *          thread, a thread requesting initialization of the same class blocks
 *          until the in-progress initialization completes.
 * @run main OtherThreadWaitsForInitialization
 */

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class OtherThreadWaitsForInitialization {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final CountDownLatch initStarted = new CountDownLatch(1);
    static final CountDownLatch releaseInit = new CountDownLatch(1);
    static volatile boolean secondDone;
    static volatile int firstValue;
    static volatile int secondValue;

    static class Slow {
        static final int VALUE;

        static {
            initStarted.countDown();
            try {
                releaseInit.await();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            VALUE = 42;
        }
    }

    public static void main(String[] args) throws Exception {
        Thread first = new Thread(() -> { firstValue = Slow.VALUE; });
        first.start();
        check(initStarted.await(10, TimeUnit.SECONDS), "first thread entered the class initializer");

        Thread second = new Thread(() -> { secondValue = Slow.VALUE; secondDone = true; });
        second.start();
        // The second thread requests initialization while the first is still
        // inside the initializer; it must block (step 2).
        Thread.sleep(300);
        check(!secondDone, "second thread waits while initialization is in progress");

        releaseInit.countDown();
        first.join(10_000);
        second.join(10_000);
        check(!first.isAlive() && !second.isAlive(), "both threads terminated");
        check(secondDone, "second thread completed after initialization finished");
        check(firstValue == 42 && secondValue == 42,
              "both threads observe the initialized value: " + firstValue + "," + secondValue);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
