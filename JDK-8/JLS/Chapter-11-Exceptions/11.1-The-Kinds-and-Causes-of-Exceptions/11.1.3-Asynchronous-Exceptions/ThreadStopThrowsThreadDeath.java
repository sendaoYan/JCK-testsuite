/*
 * @test
 * @summary JLS 11.1.3 (Java SE 8): an invocation of Thread.stop is the cause
 *          of an asynchronous exception (ThreadDeath) that can occur at any
 *          point in the execution of another thread. The specification permits
 *          a small but bounded delay before the asynchronous exception is
 *          thrown; the test only requires eventual termination within a
 *          generous timeout and does not assert a precise delay bound.
 * @run main/othervm ThreadStopThrowsThreadDeath
 */

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class ThreadStopThrowsThreadDeath {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final CountDownLatch started = new CountDownLatch(1);
    static volatile long counter;
    static volatile ThreadDeath caught;

    @SuppressWarnings("deprecation")
    static void stopThread(Thread t) {
        t.stop();
    }

    public static void main(String[] args) throws Exception {
        Thread t = new Thread(() -> {
            try {
                counter = counter + 1;
                started.countDown();
                while (true) {
                    counter = counter + 1;   // volatile access keeps loop live
                }
            } catch (ThreadDeath d) {
                caught = d;
            }
        });
        t.start();
        check(started.await(5, TimeUnit.SECONDS), "target thread started");
        stopThread(t);
        t.join(10000);
        check(!t.isAlive(), "target thread terminated after Thread.stop");
        check(caught != null, "Thread.stop caused ThreadDeath in target thread");
        check(counter > 0, "target thread executed before stop: " + counter);
        System.out.println("PASS (" + passed + " assertions)");
    }
}
