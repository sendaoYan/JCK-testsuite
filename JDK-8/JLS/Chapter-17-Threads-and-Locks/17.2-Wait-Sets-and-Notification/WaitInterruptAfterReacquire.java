/*
 * @test
 * @summary JLS 17.2.1 (Java SE 8): when a waiting thread is interrupted it
 *          re-locks m (n lock actions) before wait throws
 *          InterruptedException, so the exception is not thrown while
 *          another thread still holds the monitor.
 * @run main WaitInterruptAfterReacquire
 */

public class WaitInterruptAfterReacquire {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final Object m = new Object();

    public static void main(String[] args) throws Exception {
        final boolean[] waiting = {false};
        final boolean[] thrown = {false};
        Thread w = new Thread(() -> {
            synchronized (m) {
                waiting[0] = true;
                try {
                    m.wait();
                } catch (InterruptedException e) {
                    thrown[0] = true;
                }
            }
        });
        w.start();
        while (!waiting[0]) Thread.yield();
        while (w.getState() != Thread.State.WAITING) Thread.yield();

        synchronized (m) {
            w.interrupt();
            Thread.sleep(300);
            check(!thrown[0], "InterruptedException not thrown while monitor is held by another thread");
        }
        w.join(5000);
        check(!w.isAlive() && thrown[0], "InterruptedException thrown after reacquiring monitor");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
