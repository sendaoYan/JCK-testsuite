/*
 * @test
 * @summary JLS 17.3 / 17.2.3: interrupting a thread that is sleeping causes
 *          Thread.sleep to throw InterruptedException and clears the thread's
 *          interrupt status.
 * @run main SleepInterruptClearsStatus
 */

import java.util.concurrent.CountDownLatch;

public class SleepInterruptClearsStatus {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        final CountDownLatch sleeping = new CountDownLatch(1);
        final boolean[] threw = new boolean[1];
        final boolean[] cleared = new boolean[1];
        Thread t = new Thread(() -> {
            sleeping.countDown();
            try {
                Thread.sleep(30_000);
            } catch (InterruptedException e) {
                threw[0] = true;
                cleared[0] = !Thread.currentThread().isInterrupted();
            }
        });
        t.setDaemon(true);
        t.start();
        sleeping.await();
        Thread.sleep(50);   // let the worker enter sleep
        t.interrupt();
        t.join(5000);
        check(!t.isAlive(), "sleeping thread terminated after interrupt");
        check(threw[0], "InterruptedException thrown from Thread.sleep");
        check(cleared[0], "interrupt status cleared when sleep throws InterruptedException");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
