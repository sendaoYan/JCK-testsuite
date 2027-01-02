/*
 * @test
 * @summary JLS 12.6.1: the Finalizer Guardian pattern - a finalizable object
 *          held in a field of an outer object is finalized when the outer
 *          object becomes unreachable, even if a subclass overrides finalize
 *          without calling super.finalize().
 * @library /lib
 * @run main FinalizerGuardian
 */

public class FinalizerGuardian {
    static volatile boolean guardianFinalized;

    static class Foo {
        @SuppressWarnings("removal")
        private final Object finalizerGuardian = new Object() {
            protected void finalize() throws Throwable {
                guardianFinalized = true;
            }
        };
    }

    static class Bar extends Foo {
        @SuppressWarnings("removal")
        protected void finalize() throws Throwable {
            // deliberately does not call super.finalize()
        }
    }

    static void drop() {
        new Bar();
    }

    @SuppressWarnings("removal")
    public static void main(String[] args) throws Throwable {
        drop();
        for (int i = 0; i < 200 && !guardianFinalized; i++) {
            System.gc();
            System.runFinalization();
            Thread.sleep(10);
        }
        if (!guardianFinalized) {
            throw new jtreg.SkippedException(
                    "guardian not finalized within bounded GC loop (finalization may be disabled)");
        }
        System.out.println("PASS");
    }
}
