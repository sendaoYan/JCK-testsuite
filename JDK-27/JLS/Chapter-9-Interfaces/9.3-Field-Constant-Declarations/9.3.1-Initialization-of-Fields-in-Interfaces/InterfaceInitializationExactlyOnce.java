/*
 * @test
 * @summary JLS 9.3.1: at run time, an interface field initializer is evaluated
 *          and the field assignment performed exactly once, when the interface
 *          is initialized, even when several threads trigger initialization
 *          concurrently.
 * @run main InterfaceInitializationExactlyOnce
 */

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

public class InterfaceInitializationExactlyOnce {
    static final AtomicInteger evaluations = new AtomicInteger();

    interface Target {
        int VALUE = init();   // non-constant initializer
    }

    static int init() {
        evaluations.incrementAndGet();
        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            throw new Error(e);
        }
        return 7;
    }

    public static void main(String[] args) throws Exception {
        final CountDownLatch start = new CountDownLatch(1);
        final int N = 4;
        final int[] observed = new int[N];
        Thread[] threads = new Thread[N];
        for (int i = 0; i < N; i++) {
            final int idx = i;
            threads[i] = new Thread(() -> {
                try {
                    start.await();
                } catch (InterruptedException e) {
                    throw new Error(e);
                }
                observed[idx] = Target.VALUE;
            });
            threads[i].start();
        }
        start.countDown();
        for (Thread t : threads) t.join(30000);
        for (Thread t : threads)
            if (t.isAlive()) throw new AssertionError("worker thread hung");
        for (int v : observed)
            if (v != 7) throw new AssertionError("observed value: " + v);
        if (evaluations.get() != 1)
            throw new AssertionError("initializer evaluated "
                    + evaluations.get() + " times");
        System.out.println("PASS");
    }
}
