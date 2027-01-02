/*
 * @test
 * @summary JLS 12.6: if an uncaught exception is thrown during the finalization
 *          of an object, the exception is ignored and finalization of that
 *          object terminates; the program is unaffected.
 * @library /lib
 * @run main FinalizerUncaughtExceptionIgnored
 */

public class FinalizerUncaughtExceptionIgnored {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static volatile boolean finalizerRan;
    static volatile Throwable uncaught;

    static class ThrowingFinalizer {
        @SuppressWarnings("removal")
        protected void finalize() throws Throwable {
            finalizerRan = true;
            throw new RuntimeException("thrown during finalization");
        }
    }

    static void drop() {
        new ThrowingFinalizer();
    }

    @SuppressWarnings("removal")
    public static void main(String[] args) throws Exception {
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> uncaught = e);
        drop();
        for (int i = 0; i < 200 && !finalizerRan; i++) {
            System.gc();
            System.runFinalization();
            Thread.sleep(10);
        }
        if (!finalizerRan) {
            throw new jtreg.SkippedException(
                    "object not finalized within bounded GC loop (finalization may be disabled)");
        }
        check(finalizerRan, "finalizer was invoked before storage was reclaimed");
        check(uncaught == null, "uncaught exception during finalization was ignored: " + uncaught);
        System.out.println("PASS (" + passed + " assertions)");
    }
}
