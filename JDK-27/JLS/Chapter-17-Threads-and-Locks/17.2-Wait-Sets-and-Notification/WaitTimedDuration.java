/*
 * @test
 * @summary JLS 17.2.1: a timed wait without notification returns only after at
 *          least the specified timeout has elapsed.
 * @run main WaitTimedDuration
 */

public class WaitTimedDuration {
    public static void main(String[] args) throws Exception {
        final Object lock = new Object();
        synchronized (lock) {
            long start = System.nanoTime();
            lock.wait(250);
            long elapsedMillis = (System.nanoTime() - start) / 1_000_000;
            // The wait must last at least 250ms; allow a small tolerance for
            // timer granularity / truncation of the monotonic clock.
            if (elapsedMillis < 240)
                throw new AssertionError("timed wait returned after " + elapsedMillis
                        + "ms, expected >= 250ms");
        }
        System.out.println("PASS");
    }
}
