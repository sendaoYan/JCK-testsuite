/*
 * @test
 * @summary JLS 17.2.1 (Java SE 8): a timed wait throws IllegalArgumentException
 *          if the millisecs argument is negative or the nanosecs argument is
 *          not in the range 0-999999.
 * @run main WaitArgumentsValidation
 */

public class WaitArgumentsValidation {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final Object m = new Object();

    static void expectIAE(long ms, int ns, boolean hasNs) {
        synchronized (m) {
            try {
                if (hasNs) m.wait(ms, ns); else m.wait(ms);
                check(false, "wait(" + ms + (hasNs ? "," + ns : "") + ") did not throw");
            } catch (IllegalArgumentException expected) {
                passed++;
            } catch (InterruptedException e) {
                check(false, "unexpected InterruptedException");
            }
        }
    }

    public static void main(String[] args) {
        expectIAE(-1, 0, false);
        expectIAE(0, 1000000, true);
        expectIAE(0, -1, true);
        expectIAE(-1, 0, true);
        System.out.println("PASS (" + passed + " assertions)");
    }
}
