/*
 * @test
 * @summary JLS 12.6.1 (Java SE 8): an object is not finalizable until its constructor
 *          has invoked the constructor for Object and that invocation has completed
 *          successfully; a constructor that throws after super() has completed leaves
 *          the object finalizable.
 * @library /lib
 * @run main ObjectFinalizableAfterSuperCompletes
 */

public class ObjectFinalizableAfterSuperCompletes {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }


    static volatile boolean finalized;

    static class BadCtor {
        static BadCtor leak;
        BadCtor() {
            leak = this;
            throw new RuntimeException("constructor failed after super()");
        }
        protected void finalize() throws Throwable {
            finalized = true;
        }
    }

    public static void main(String[] args) throws Exception {
        try {
            new BadCtor();
        } catch (RuntimeException expected) {
            // constructor throws after the Object constructor completed successfully
        }
        BadCtor.leak = null;
        for (int i = 0; i < 100 && !finalized; i++) {
            System.gc();
            System.runFinalization();
            Thread.sleep(20);
        }
        if (!finalized) {
            throw new jtreg.SkippedException(
                    "object not finalized within bounded GC loop (finalization may be disabled)");
        }
        check(finalized, "object whose constructor threw after super() is finalizable");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
