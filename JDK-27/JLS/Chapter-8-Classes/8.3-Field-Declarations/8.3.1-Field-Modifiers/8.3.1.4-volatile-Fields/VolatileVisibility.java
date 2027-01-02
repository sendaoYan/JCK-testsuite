/*
 * @test
 * @summary JLS 8.3.1.4 (Example 8.3.1.4-1): a volatile write happens-before a
 *          later volatile read of the same field, so data written before the
 *          volatile flag is visible after the flag is observed; with volatile
 *          i and j updated as "i++; j++", the shared value of j is never
 *          greater than that of i (reading j first and then i, per the spec's
 *          example note that reading i first could observe j much larger).
 * @run main VolatileVisibility
 */
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

public class VolatileVisibility {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    static int data;
    static volatile boolean ready;

    static volatile int i = 0, j = 0;

    public static void main(String[] args) throws Exception {
        AtomicReference<Throwable> error = new AtomicReference<>();

        // Part 1: a non-volatile write followed by a volatile write is visible
        // to a thread that reads the volatile field and observes the new value.
        for (int iter = 0; iter < 100; iter++) {
            data = 0;
            ready = false;
            final int value = iter + 1;
            Thread writer = new Thread(() -> {
                data = value;
                ready = true;
            }, "writer-" + iter);
            Thread reader = new Thread(() -> {
                while (!ready) Thread.onSpinWait();
                int seen = data;
                if (seen != value)
                    throw new AssertionError("data not visible: " + seen + " expected " + value);
            }, "reader-" + iter);
            writer.start();
            reader.start();
            writer.join(10_000);
            reader.join(10_000);
            if (writer.isAlive() || reader.isAlive()) {
                writer.interrupt();
                reader.interrupt();
                throw new AssertionError("timed out in iteration " + iter);
            }
        }

        // Part 2: with volatile i and j and a single writer doing i++; j++,
        // reading j and then i must observe i >= j.
        final int updates = 100_000;
        i = 0;
        j = 0;
        Thread one = new Thread(() -> {
            for (int k = 0; k < updates; k++) { i++; j++; }
        }, "one");
        Thread two = new Thread(() -> {
            try {
                long spins = 0;
                while (one.isAlive() || j < updates) {
                    int observedJ = j;
                    int observedI = i;
                    if (observedI < observedJ)
                        throw new AssertionError("observed j > i: i=" + observedI + " j=" + observedJ);
                    spins++;
                    if (spins > 200_000_000L) break;
                }
            } catch (Throwable t) {
                error.compareAndSet(null, t);
            }
        }, "two");
        one.start();
        two.start();
        one.join(20_000);
        two.join(20_000);
        if (one.isAlive() || two.isAlive()) {
            one.interrupt();
            two.interrupt();
            throw new AssertionError("timed out in i++/j++ part");
        }
        check(error.get() == null, "volatile ordering violation: " + error.get());
        check(i == updates && j == updates, "both updates completed: i=" + i + " j=" + j);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
