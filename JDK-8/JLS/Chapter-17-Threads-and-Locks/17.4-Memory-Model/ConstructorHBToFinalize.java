/*
 * @test
 * @summary JLS 17.4.5 (Java SE 8): there is a happens-before edge from the
 *          end of a constructor of an object to the start of a finalizer for
 *          that object, so finalize() sees the final field value assigned in
 *          the constructor.
 * @run main ConstructorHBToFinalize
 */

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class ConstructorHBToFinalize {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final CountDownLatch done = new CountDownLatch(1);
    static volatile int observed = -1;

    static class Tracked {
        final int value;

        Tracked(int v) { value = v; }

        protected void finalize() throws Throwable {
            observed = value;
            done.countDown();
            super.finalize();
        }
    }

    static void make() {
        new Tracked(42);
    }

    public static void main(String[] args) throws Exception {
        make();
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (!done.await(100, TimeUnit.MILLISECONDS) && System.nanoTime() < deadline) {
            System.gc();
        }
        check(done.getCount() == 0, "finalizer invoked");
        check(observed == 42, "finalizer saw final field value " + observed);
        System.out.println("PASS (" + passed + " assertions)");
    }
}
