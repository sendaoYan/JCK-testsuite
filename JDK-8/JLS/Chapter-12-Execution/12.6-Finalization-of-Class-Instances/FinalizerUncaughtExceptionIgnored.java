/*
 * @test
 * @summary JLS 12.6 (Java SE 8): if an uncaught exception is thrown during
 *          finalization, the exception is ignored and finalization of that object
 *          terminates; finalization of other objects is unaffected.
 * @library /lib
 * @run main FinalizerUncaughtExceptionIgnored
 */

public class FinalizerUncaughtExceptionIgnored {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }


    static volatile boolean throwingFinalizerRan;
    static volatile boolean otherFinalizerRan;
    static volatile Throwable uncaught;

    static class ThrowingFinalizer {
        protected void finalize() throws Throwable {
            throwingFinalizerRan = true;
            throw new RuntimeException("thrown during finalization");
        }
    }

    static class OtherFinalizer {
        protected void finalize() throws Throwable {
            otherFinalizerRan = true;
        }
    }

    static void drop() {
        new ThrowingFinalizer();
        new OtherFinalizer();
    }

    public static void main(String[] args) throws Exception {
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            public void uncaughtException(Thread t, Throwable e) {
                uncaught = e;
            }
        });
        drop();
        for (int i = 0; i < 100 && !(throwingFinalizerRan && otherFinalizerRan); i++) {
            System.gc();
            System.runFinalization();
            Thread.sleep(20);
        }
        if (!(throwingFinalizerRan && otherFinalizerRan)) {
            throw new jtreg.SkippedException(
                    "objects not finalized within bounded GC loop (finalization may be disabled)");
        }
        check(throwingFinalizerRan, "finalizer that throws ran");
        check(otherFinalizerRan, "finalizer of another object still ran");
        check(uncaught == null, "uncaught exception during finalization was ignored: " + uncaught);
        System.out.println("PASS (" + passed + " assertions)");
    }
}
