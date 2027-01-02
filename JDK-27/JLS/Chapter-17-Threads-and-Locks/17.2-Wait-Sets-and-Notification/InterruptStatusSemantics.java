/*
 * @test
 * @summary JLS 17.2.3: interrupt() sets the interruption status;
 *          isInterrupted() observes it without clearing it; the static
 *          Thread.interrupted() observes and clears the current thread's own
 *          status; interrupting a thread that is not waiting throws no
 *          exception and leaves the status observable.
 * @run main InterruptStatusSemantics
 */

import java.util.concurrent.CountDownLatch;

public class InterruptStatusSemantics {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        Thread.currentThread().interrupt();
        check(Thread.currentThread().isInterrupted(), "isInterrupted() observes the status");
        check(Thread.currentThread().isInterrupted(), "isInterrupted() does not clear the status");
        check(Thread.interrupted(), "static interrupted() observes the status");
        check(!Thread.currentThread().isInterrupted(), "static interrupted() clears the status");
        check(!Thread.interrupted(), "status is clear after interrupted()");

        final CountDownLatch running = new CountDownLatch(1);
        final boolean[] observed = new boolean[1];
        final Throwable[] thrown = new Throwable[1];
        Thread t = new Thread(() -> {
            try {
                running.countDown();
                long end = System.nanoTime() + 200_000_000L;
                while (System.nanoTime() < end) {
                    Thread.onSpinWait();
                }
                observed[0] = Thread.currentThread().isInterrupted();
            } catch (Throwable e) {
                thrown[0] = e;
            }
        });
        t.setDaemon(true);
        t.start();
        running.await();
        t.interrupt();
        t.join(5000);
        check(!t.isAlive(), "interrupted non-waiting thread terminated");
        check(thrown[0] == null, "interrupting a non-waiting thread throws nothing: " + thrown[0]);
        check(observed[0], "non-waiting thread observes its interrupt status");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
