/*
 * @test
 * @summary JLS 17.5 / 17.5.1: a reference to a fully constructed object that is
 *          published through a data race (a plain, non-volatile field) still
 *          lets the reader see the correctly initialized value of its final
 *          field (final-field freeze). Double-checked locking with a
 *          non-volatile field therefore returns a fully constructed Helper whose
 *          final field is visible, and the synchronized re-check constructs
 *          exactly one instance.
 * @run main DoubleCheckedLockingTest
 */

public class DoubleCheckedLockingTest {
    static final class Helper {
        final int value;
        Helper(int v) { value = v; }
    }

    static final class Foo {
        // Non-volatile: publication relies on the final-field freeze (JLS 17.5),
        // not on a volatile write/read happens-before edge.
        private Helper helper;
        Helper getHelper() {
            Helper localRef = helper;
            if (localRef == null) {
                synchronized (this) {
                    localRef = helper;
                    if (localRef == null) {
                        helper = localRef = new Helper(42);
                    }
                }
            }
            return localRef;
        }
    }

    public static void main(String[] args) throws Exception {
        final int rounds = 100;
        final int N = 8;

        for (int round = 0; round < rounds; round++) {
            final Foo foo = new Foo();
            final Thread[] threads = new Thread[N];
            final Helper[] results = new Helper[N];
            final boolean[] ok = new boolean[N];

            for (int i = 0; i < N; i++) {
                final int idx = i;
                threads[i] = new Thread(() -> {
                    Helper h = foo.getHelper();
                    results[idx] = h;
                    ok[idx] = (h != null && h.value == 42);
                });
            }
            for (Thread t : threads) t.start();
            for (Thread t : threads) t.join(5000);
            for (Thread t : threads) {
                if (t.isAlive()) throw new AssertionError("worker did not finish");
            }

            for (int i = 0; i < N; i++) {
                if (!ok[i]) throw new AssertionError("round " + round + ": thread " + i
                        + " saw a bad helper");
                if (results[i] != results[0]) throw new AssertionError("round " + round
                        + ": not a single helper instance");
            }
        }

        System.out.println("PASS");
    }
}
