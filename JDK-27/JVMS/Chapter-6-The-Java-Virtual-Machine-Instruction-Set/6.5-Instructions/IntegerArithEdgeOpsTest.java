/*
 * @test
 * @summary JVMS 6.5: imul/lmul/isub/lsub overflow wraps to the low bits;
 *          ineg/lneg(MIN_VALUE) returns MIN_VALUE without throwing; irem/lrem
 *          by zero throws ArithmeticException; MIN_VALUE % -1 is 0; ldiv
 *          MIN_VALUE / -1 is MIN_VALUE; iinc wraps without throwing.
 * @compile IntegerArithEdgeOps.jasm
 * @run main IntegerArithEdgeOpsTest
 */

public class IntegerArithEdgeOpsTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        check(IntegerArithEdgeOps.imul(Integer.MAX_VALUE, 2) == -2, "imul MAX*2 wraps to -2");
        check(IntegerArithEdgeOps.lmul(Long.MAX_VALUE, 2L) == -2L, "lmul MAX*2 wraps to -2");
        check(IntegerArithEdgeOps.isub(Integer.MIN_VALUE, 1) == Integer.MAX_VALUE,
              "isub MIN-1 wraps to MAX");
        check(IntegerArithEdgeOps.lsub(Long.MIN_VALUE, 1L) == Long.MAX_VALUE,
              "lsub MIN-1 wraps to MAX");

        check(IntegerArithEdgeOps.ineg(Integer.MIN_VALUE) == Integer.MIN_VALUE,
              "ineg MIN_VALUE returns MIN_VALUE");
        check(IntegerArithEdgeOps.lneg(Long.MIN_VALUE) == Long.MIN_VALUE,
              "lneg MIN_VALUE returns MIN_VALUE");
        check(IntegerArithEdgeOps.ineg(5) == -5, "ineg 5");
        check(IntegerArithEdgeOps.lneg(5L) == -5L, "lneg 5");

        try {
            IntegerArithEdgeOps.irem(1, 0);
            throw new AssertionError("irem by zero did not throw");
        } catch (ArithmeticException e) {
            check(true, "irem by zero throws ArithmeticException");
        }
        try {
            IntegerArithEdgeOps.lrem(1L, 0L);
            throw new AssertionError("lrem by zero did not throw");
        } catch (ArithmeticException e) {
            check(true, "lrem by zero throws ArithmeticException");
        }

        check(IntegerArithEdgeOps.irem(Integer.MIN_VALUE, -1) == 0, "irem MIN % -1 = 0");
        check(IntegerArithEdgeOps.lrem(Long.MIN_VALUE, -1L) == 0L, "lrem MIN % -1 = 0");
        check(IntegerArithEdgeOps.ldiv(Long.MIN_VALUE, -1L) == Long.MIN_VALUE,
              "ldiv MIN / -1 = MIN");

        check(IntegerArithEdgeOps.iincWrap() == Integer.MIN_VALUE,
              "iinc MAX + 1 wraps to MIN");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
