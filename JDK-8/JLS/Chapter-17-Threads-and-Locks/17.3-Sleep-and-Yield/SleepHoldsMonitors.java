/*
 * @test
 * @summary JLS 17.3 (Java SE 8): Thread.sleep causes the current thread to
 *          cease execution but does not cause it to lose ownership of any
 *          monitors it has acquired.
 * @run main SleepHoldsMonitors
 */

public class SleepHoldsMonitors {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final Object m = new Object();

    public static void main(String[] args) throws Exception {
        final boolean[] started = {false};
        final boolean[] aDone = {false};
        Thread a = new Thread(() -> {
            synchronized (m) {
                started[0] = true;
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    throw new AssertionError(e);
                }
                aDone[0] = true;
            }
        });
        a.start();
        while (!started[0]) Thread.yield();

        final boolean[] bEntered = {false};
        Thread b = new Thread(() -> { synchronized (m) { bEntered[0] = true; } });
        Thread.sleep(100);
        b.start();
        Thread.sleep(150);
        check(!bEntered[0], "other thread cannot enter monitor while sleeper holds it");
        check(!aDone[0], "sleeper still sleeping at sample point");

        a.join(5000);
        b.join(5000);
        check(!a.isAlive() && !b.isAlive(), "both threads finished");
        check(bEntered[0], "other thread entered after sleeper released monitor");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
