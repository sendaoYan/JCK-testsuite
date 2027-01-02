/*
 * @test
 * @summary JLS 17.4.4 (Java SE 8): if thread T1 interrupts thread T2, the
 *          interrupt synchronizes-with any point where another thread
 *          detects that T2 was interrupted (here T2 catching
 *          InterruptedException from wait); writes by T1 before the interrupt
 *          are therefore visible to T2 after the exception.
 * @run main InterruptSynchronizesWith
 */

public class InterruptSynchronizesWith {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final Object m = new Object();
    static int data;

    public static void main(String[] args) throws Exception {
        final int ROUNDS = 1000;
        for (int round = 0; round < ROUNDS; round++) {
            data = 0;
            final int[] seen = {-1};
            final boolean[] gotIE = {false};
            Thread t = new Thread(() -> {
                synchronized (m) {
                    try {
                        m.wait();
                    } catch (InterruptedException e) {
                        gotIE[0] = true;
                        seen[0] = data;
                    }
                }
            });
            t.start();
            while (t.getState() != Thread.State.WAITING) Thread.yield();
            data = 42;          // T1 write happens-before interrupt
            t.interrupt();      // interrupt synchronizes-with T2 detecting it
            t.join(5000);
            check(!t.isAlive() && gotIE[0], "round " + round + " wait threw InterruptedException");
            check(seen[0] == 42, "round " + round + " saw data=" + seen[0]);
        }
        System.out.println("PASS (" + passed + " assertions)");
    }
}
