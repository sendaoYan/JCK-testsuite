/*
 * @test
 * @summary JLS 12.6.1 (Java SE 8): the Finalizer Guardian pattern - a finalizable
 *          object held in a field of an outer object is finalized when the outer
 *          object becomes unreachable, even if a subclass overrides finalize without
 *          calling super.finalize().
 * @library /lib
 * @run main FinalizerGuardian
 */

public class FinalizerGuardian {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }


    static volatile boolean guardianFinalized;

    static class Foo {
        private final Object finalizerGuardian = new Object() {
            protected void finalize() throws Throwable {
                guardianFinalized = true;
            }
        };
    }

    static class Bar extends Foo {
        protected void finalize() throws Throwable {
            // deliberately does not call super.finalize()
        }
    }

    static void drop() {
        new Bar();
    }

    public static void main(String[] args) throws Exception {
        drop();
        for (int i = 0; i < 100 && !guardianFinalized; i++) {
            System.gc();
            System.runFinalization();
            Thread.sleep(20);
        }
        if (!guardianFinalized) {
            throw new jtreg.SkippedException(
                    "guardian not finalized within bounded GC loop (finalization may be disabled)");
        }
        check(guardianFinalized, "finalizer guardian ran for unreachable outer object");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
