/*
 * @test
 * @summary JLS 17.2.1: if the thread is interrupted when it invokes wait, an
 *          InterruptedException is thrown immediately (without waiting for a
 *          notification or the timeout) and the thread's interruption status is
 *          set to false.
 * @run main WaitAlreadyInterrupted
 */

public class WaitAlreadyInterrupted {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        final Object lock = new Object();
        synchronized (lock) {
            Thread.currentThread().interrupt();
            check(Thread.currentThread().isInterrupted(), "interrupt status set before wait");
            long start = System.nanoTime();
            try {
                lock.wait(2_000);
                throw new AssertionError("wait did not throw InterruptedException");
            } catch (InterruptedException expected) {
                long elapsedMillis = (System.nanoTime() - start) / 1_000_000;
                check(elapsedMillis < 1_000,
                        "already-interrupted wait returned promptly: " + elapsedMillis + "ms");
            }
            check(!Thread.currentThread().isInterrupted(),
                    "interrupt status cleared when wait throws InterruptedException");
        }
        System.out.println("PASS (" + passed + " assertions)");
    }
}
