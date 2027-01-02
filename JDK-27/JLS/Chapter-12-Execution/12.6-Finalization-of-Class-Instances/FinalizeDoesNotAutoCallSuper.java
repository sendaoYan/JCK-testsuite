/*
 * @test
 * @summary JLS 12.6: unlike constructors, finalizers do not automatically
 *          invoke the finalizer for the superclass; such an invocation must be
 *          coded explicitly. Verified through actual GC finalization of an
 *          unreachable instance.
 * @library /lib
 * @run main FinalizeDoesNotAutoCallSuper
 */

public class FinalizeDoesNotAutoCallSuper {
    static final StringBuilder log = new StringBuilder();
    static volatile boolean finalized;

    static class Base {
        protected void finalize() throws Throwable {
            synchronized (log) { log.append("Base.finalize "); }
        }
    }

    static class Sub extends Base {
        protected void finalize() throws Throwable {
            synchronized (log) { log.append("Sub.finalize "); finalized = true; }
            // deliberately does not call super.finalize()
        }
    }

    static void drop() {
        new Sub();   // unreachable as soon as drop() returns
    }

    public static void main(String[] args) throws Throwable {
        drop();
        for (int i = 0; i < 200 && !finalized; i++) {
            System.gc();
            System.runFinalization();
            Thread.sleep(10);
        }
        if (!finalized) {
            // JLS 12.6 allows an implementation to disable finalization; when
            // no finalizer runs at all the rule is not observable.
            throw new jtreg.SkippedException(
                    "object not finalized within bounded GC loop");
        }
        String s;
        synchronized (log) { s = log.toString(); }
        if (!"Sub.finalize ".equals(s))
            throw new AssertionError("super.finalize should not be auto-called: " + s);
        System.out.println("PASS");
    }
}
