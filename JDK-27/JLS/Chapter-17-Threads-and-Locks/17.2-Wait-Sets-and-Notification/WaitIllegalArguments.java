/*
 * @test
 * @summary JLS 17.2.1: a timed wait throws IllegalArgumentException when the
 *          millisecs argument is negative or the nanosecs argument is not in
 *          the range 0-999999; the monitor is still held afterward.
 * @run main WaitIllegalArguments
 */

public class WaitIllegalArguments {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface WaitCall {
        void call() throws InterruptedException;
    }

    static void expectIAE(WaitCall c, String what) {
        try {
            c.call();
            throw new AssertionError(what + " did not throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            passed++;
        } catch (InterruptedException e) {
            throw new AssertionError(what + " threw InterruptedException instead", e);
        }
    }

    public static void main(String[] args) throws Exception {
        final Object lock = new Object();
        synchronized (lock) {
            expectIAE(() -> lock.wait(-1), "wait(-1)");
            expectIAE(() -> lock.wait(1, -1), "wait(1, -1)");
            expectIAE(() -> lock.wait(-1, 0), "wait(-1, 0)");
            expectIAE(() -> lock.wait(0, 1_000_000), "wait(0, 1000000)");
            expectIAE(() -> lock.wait(1, 1_000_000), "wait(1, 1000000)");
            check(Thread.holdsLock(lock), "monitor still held after IllegalArgumentException");
        }
        System.out.println("PASS (" + passed + " assertions)");
    }
}
