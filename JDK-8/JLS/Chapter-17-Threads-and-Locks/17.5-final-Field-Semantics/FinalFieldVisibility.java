/*
 * @test
 * @summary JLS 17.5 (Java SE 8): a thread that sees a reference to a fully
 *          constructed object -- even via an unsynchronized (data-race)
 *          publication through a plain field -- sees the correctly initialized
 *          value of its final field (final-field freeze).
 * @run main FinalFieldVisibility
 */

import java.util.concurrent.CountDownLatch;

public class FinalFieldVisibility {
    static final class Holder {
        final int value;
        Holder(int v) { value = v; }
    }

    static Holder holder;   // plain field: no happens-before, only the final-field freeze

    public static void main(String[] args) throws Exception {
        final int N = 100_000;
        final CountDownLatch start = new CountDownLatch(1);
        final int[] checked = new int[1];
        final int[] bad = new int[1];

        Thread writer = new Thread(() -> {
            try {
                start.await();
            } catch (InterruptedException e) {
                throw new AssertionError(e);
            }
            for (int i = 0; i < N; i++) {
                holder = new Holder(42);
            }
        });

        Thread reader = new Thread(() -> {
            try {
                start.await();
            } catch (InterruptedException e) {
                throw new AssertionError(e);
            }
            Holder h;
            while ((h = holder) == null) {
                Thread.yield();
            }
            for (int i = 0; i < N; i++) {
                Holder cur = holder;
                if (cur != null) {
                    checked[0]++;
                    if (cur.value != 42) bad[0]++;
                }
            }
        });

        writer.start();
        reader.start();
        start.countDown();
        writer.join(30000);
        reader.join(30000);

        if (writer.isAlive() || reader.isAlive())
            throw new AssertionError("worker did not finish");
        if (checked[0] == 0)
            throw new AssertionError("reader never observed a published holder");
        if (bad[0] != 0)
            throw new AssertionError("observed " + bad[0] + " bad final field values");

        System.out.println("PASS (" + checked[0] + " observations)");
    }
}
