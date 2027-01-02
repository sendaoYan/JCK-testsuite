/*
 * @test
 * @summary JLS 17.2.1 (Java SE 8): wait(0) and wait(0, 0) are equivalent to
 *          wait(); they wait until notified (or interrupted), not for zero
 *          milliseconds.
 * @run main WaitZeroEquivalentToWait
 */

public class WaitZeroEquivalentToWait {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final Object m = new Object();

    public static void main(String[] args) throws Exception {
        for (int mode = 0; mode < 2; mode++) {
            final int md = mode;
            final boolean[] returned = {false};
            final boolean[] ie = {false};
            Thread t = new Thread(() -> {
                synchronized (m) {
                    try {
                        if (md == 0) m.wait(0); else m.wait(0, 0);
                        returned[0] = true;
                    } catch (InterruptedException e) {
                        ie[0] = true;
                    }
                }
            });
            t.start();
            while (t.getState() != Thread.State.WAITING) Thread.yield();
            Thread.sleep(100);
            check(!returned[0] && !ie[0],
                    "wait(" + (mode == 0 ? "0" : "0,0") + ") blocks until notified");
            synchronized (m) { m.notifyAll(); }
            t.join(5000);
            check(!t.isAlive() && returned[0] && !ie[0],
                    "wait(" + (mode == 0 ? "0" : "0,0") + ") returns normally after notify");
        }
        System.out.println("PASS (" + passed + " assertions)");
    }
}
