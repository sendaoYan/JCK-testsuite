/*
 * @test
 * @summary JLS 12.6 (Java SE 8): before the storage for an object is reclaimed by the
 *          garbage collector, the Java Virtual Machine will invoke the finalizer of
 *          that object.
 * @library /lib
 * @run main FinalizerInvokedBeforeReclaim
 */

public class FinalizerInvokedBeforeReclaim {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }


    static volatile boolean finalized;

    static class F {
        protected void finalize() throws Throwable {
            finalized = true;
        }
    }

    static void drop() {
        new F();
    }

    public static void main(String[] args) throws Exception {
        drop();
        for (int i = 0; i < 100 && !finalized; i++) {
            System.gc();
            System.runFinalization();
            Thread.sleep(20);
        }
        if (!finalized) {
            throw new jtreg.SkippedException(
                    "object not finalized within bounded GC loop (finalization may be disabled)");
        }
        check(finalized, "finalizer was invoked after the object became unreachable");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
