/*
 * @test
 * @summary JLS 17.4.4 / 17.4.5: an interrupt action by thread T1 synchronizes
 *          with any point where T2 determines that it has been interrupted
 *          (e.g. by catching InterruptedException from wait), so plain writes
 *          made by T1 before interrupt() are visible to T2 after the interrupt
 *          is detected.
 * @run main InterruptSynchronizesWith
 */

import java.util.concurrent.CountDownLatch;

public class InterruptSynchronizesWith {
    static int data;
    static final Object lock = new Object();

    public static void main(String[] args) throws Exception {
        final int ROUNDS = 500;
        for (int round = 0; round < ROUNDS; round++) {
            data = 0;
            final int value = round + 1;
            final int[] seen = new int[1];
            final boolean[] threw = new boolean[1];
            final CountDownLatch ready = new CountDownLatch(1);
            Thread t = new Thread(() -> {
                synchronized (lock) {
                    ready.countDown();
                    try {
                        lock.wait();
                    } catch (InterruptedException e) {
                        threw[0] = true;
                        seen[0] = data;
                    }
                }
            });
            t.setDaemon(true);
            t.start();
            ready.await();
            // Acquiring and releasing the monitor waits until t has called
            // wait() and released it; t is then in the wait set.
            synchronized (lock) { }
            data = value;      // plain write, no lock held
            t.interrupt();     // synchronizes-with t's detection of the interrupt
            t.join(5000);
            if (t.isAlive()) throw new AssertionError("round " + round + ": thread stuck");
            if (!threw[0]) throw new AssertionError("round " + round + ": InterruptedException not thrown");
            if (seen[0] != value) throw new AssertionError("round " + round
                    + ": saw stale data " + seen[0] + ", expected " + value);
        }
        System.out.println("PASS");
    }
}
