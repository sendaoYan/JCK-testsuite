/*
 * @test
 * @summary JLS 17.2.4 (Java SE 8): if a thread is both notified and
 *          interrupted while waiting, it either returns normally with the
 *          interrupt still pending or throws InterruptedException; it may
 *          not reset the interrupt status and return normally.  Notifications
 *          cannot be lost: with two waiters and one notify, at least one
 *          waiter returns normally.
 * @run main WaitNotifyInterruptInteraction
 */

public class WaitNotifyInterruptInteraction {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final Object m = new Object();

    public static void main(String[] args) throws Exception {
        final int ROUNDS = 10_000;
        for (int round = 0; round < ROUNDS; round++) {
            final boolean[] normal1 = {false};
            final boolean[] ie1 = {false};
            final boolean[] pending1 = {false};
            final boolean[] normal2 = {false};
            final boolean[] ie2 = {false};

            Thread w1 = new Thread(() -> {
                synchronized (m) {
                    try {
                        m.wait();
                        normal1[0] = true;
                        pending1[0] = Thread.currentThread().isInterrupted();
                    } catch (InterruptedException e) {
                        ie1[0] = true;
                    }
                }
            });
            Thread w2 = new Thread(() -> {
                synchronized (m) {
                    try {
                        m.wait();
                        normal2[0] = true;
                    } catch (InterruptedException e) {
                        ie2[0] = true;
                    }
                }
            });
            w1.start();
            w2.start();
            while (w1.getState() != Thread.State.WAITING
                    || w2.getState() != Thread.State.WAITING) {
                Thread.yield();
            }

            boolean skip = false;
            boolean interruptFirst = (round & 1) == 0;
            synchronized (m) {
                if (w1.getState() != Thread.State.WAITING
                        || w2.getState() != Thread.State.WAITING) {
                    // A spurious wake-up happened before we could notify/interrupt.
                    m.notifyAll();
                    skip = true;
                } else if (interruptFirst) {
                    w1.interrupt();
                    m.notify();
                } else {
                    m.notify();
                    w1.interrupt();
                }
            }
            w1.join(5000);
            if (w1.isAlive()) throw new AssertionError("w1 stuck in round " + round);
            if (skip) {
                w2.join(5000);
                if (w2.isAlive()) throw new AssertionError("w2 stuck in round " + round);
                continue;
            }
            synchronized (m) { m.notifyAll(); }
            w2.join(5000);
            if (w2.isAlive()) throw new AssertionError("w2 stuck in round " + round);

            boolean w1Ok = (normal1[0] && pending1[0]) || ie1[0];
            check(w1Ok, "round " + round + ": normal=" + normal1[0]
                    + " pending=" + pending1[0] + " ie=" + ie1[0]);
            check(!(normal1[0] && ie1[0]), "round " + round + ": exclusive outcomes");
            check(normal1[0] || normal2[0],
                    "round " + round + ": notification not lost");
        }
        System.out.println("PASS (" + passed + " assertions)");
    }
}
