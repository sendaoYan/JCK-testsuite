/*
 * @test
 * @summary JLS 16.2.15 (Java SE 8): V is definitely unassigned before a
 *          finally block only if V is definitely unassigned after the try
 *          block and before every return statement that belongs to the try
 *          block; a blank final local is definitely unassigned before a
 *          return, so it may be assigned in the finally block after a return.
 *          (javac 8 accepts this; the review suggestion labelled it a
 *          compile/fail case.)
 * @run main TryReturnFinallyBlankFinalDA
 */

public class TryReturnFinallyBlankFinalDA {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    int observed;

    int run() {
        final int k;
        try {
            return 0;
        } finally {
            k = 1;
            observed = k;
        }
    }

    public static void main(String[] args) {
        TryReturnFinallyBlankFinalDA t = new TryReturnFinallyBlankFinalDA();
        check(t.run() == 0, "try return value preserved");
        check(t.observed == 1, "blank final assigned in finally after return");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
