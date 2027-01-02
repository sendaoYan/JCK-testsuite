/*
 * @test
 * @summary JLS 17.4.8 (Java SE 8), Example 17.4.8-1: happens-before
 *          consistency alone would allow out-of-thin-air values; the
 *          causality requirements forbid the execution r1 == 1 && r2 == 1 of
 *          the correctly synchronized litmus program.
 * @run main CausalityNoOutOfThinAir
 */

import java.util.concurrent.CyclicBarrier;

public class CausalityNoOutOfThinAir {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int x, y;
    static int r1, r2;

    static final int ROUNDS = 100_000;

    public static void main(String[] args) throws Exception {
        final CyclicBarrier barrier = new CyclicBarrier(3);
        Thread t1 = new Thread(() -> {
            try {
                for (int i = 0; i < ROUNDS; i++) {
                    barrier.await();
                    r1 = x;
                    if (r1 != 0) y = 1;
                    barrier.await();
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        Thread t2 = new Thread(() -> {
            try {
                for (int i = 0; i < ROUNDS; i++) {
                    barrier.await();
                    r2 = y;
                    if (r2 != 0) x = 1;
                    barrier.await();
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        t1.start();
        t2.start();

        int bad = 0;
        for (int i = 0; i < ROUNDS; i++) {
            x = 0;
            y = 0;
            r1 = 0;
            r2 = 0;
            barrier.await();
            barrier.await();
            if (r1 == 1 && r2 == 1) bad++;
        }
        t1.join();
        t2.join();

        check(bad == 0, "no out-of-thin-air execution observed (" + bad + " of " + ROUNDS + ")");
        System.out.println("PASS (" + passed + " assertions, " + ROUNDS + " rounds)");
    }
}
