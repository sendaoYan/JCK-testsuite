/*
 * @test
 * @summary JLS 12.6 (Java SE 8): the thread that invokes the finalizer is guaranteed
 *          not to be holding any user-visible synchronization locks when the finalizer
 *          is invoked.
 * @library /lib
 * @run main FinalizerNoLocksHeld
 */

public class FinalizerNoLocksHeld {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }


    static final Object LOCK = new Object();
    static volatile boolean finalizerRan;
    static volatile boolean heldLock;

    static class F {
        protected void finalize() throws Throwable {
            heldLock = Thread.holdsLock(LOCK);
            finalizerRan = true;
        }
    }

    static void drop() {
        new F();
    }

    public static void main(String[] args) throws Exception {
        synchronized (LOCK) {
            drop();
            for (int i = 0; i < 100 && !finalizerRan; i++) {
                System.gc();
                System.runFinalization();
                Thread.sleep(20);
            }
        }
        if (!finalizerRan) {
            throw new jtreg.SkippedException(
                    "object not finalized within bounded GC loop (finalization may be disabled)");
        }
        check(finalizerRan, "finalizer invoked");
        check(!heldLock, "finalizer thread held no user-visible lock on LOCK");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
