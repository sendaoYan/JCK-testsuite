/*
 * @test
 * @summary JLS 17.5 (Java SE 8), Example 17.5-1: a thread that sees a
 *          reference to an object published through a data race (a plain
 *          static field, no synchronization) is guaranteed to see the
 *          correctly initialized value of the object's final field x; the
 *          non-final field y is not asserted because it may be seen as 0.
 * @run main FinalFieldExampleVisibility
 */

public class FinalFieldExampleVisibility {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class FinalFieldExample {
        final int x;
        int y;
        static FinalFieldExample f;   // plain field: data-race publication

        FinalFieldExample() {
            x = 3;
            y = 4;
        }
    }

    public static void main(String[] args) throws Exception {
        final int N = 100_000;
        final int READERS = 4;
        final boolean[] bad = new boolean[READERS];
        final int[] observed = new int[READERS];

        Thread writer = new Thread(() -> {
            for (int i = 0; i < N; i++) {
                FinalFieldExample.f = new FinalFieldExample();
            }
        });

        Thread[] readers = new Thread[READERS];
        for (int r = 0; r < READERS; r++) {
            final int id = r;
            readers[r] = new Thread(() -> {
                for (int i = 0; i < N; i++) {
                    FinalFieldExample f = FinalFieldExample.f;
                    if (f != null) {
                        observed[id]++;
                        int i2 = f.x;   // guaranteed to see 3
                        if (i2 != 3) bad[id] = true;
                        // f.y is not final and could be seen as 0: not asserted.
                    }
                }
            });
        }

        for (Thread t : readers) t.start();
        writer.start();
        writer.join(30000);
        for (Thread t : readers) t.join(30000);

        for (int r = 0; r < READERS; r++) {
            check(!bad[r], "reader " + r + " always saw f.x == 3");
            check(observed[r] > 0, "reader " + r + " observed a published object");
        }
        check(FinalFieldExample.f != null && FinalFieldExample.f.x == 3,
                "final published object has x == 3");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
