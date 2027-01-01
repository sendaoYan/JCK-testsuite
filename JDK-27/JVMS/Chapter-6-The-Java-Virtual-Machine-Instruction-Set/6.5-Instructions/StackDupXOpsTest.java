/*
 * @test
 * @summary JVMS 6.5: dup_x1/dup_x2/dup2_x1/dup2_x2, including every form
 *          involving a category-2 (long/double) operand, verifying the exact
 *          duplicated operand-stack ordering per form via a position-weighted
 *          (non-commutative) encoding.
 * @compile StackDupXOps.jasm
 * @run main StackDupXOpsTest
 */

public class StackDupXOpsTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        check(StackDupXOps.dupX1Form1() == 737, "dup_x1 (both cat-1)");
        check(StackDupXOps.dupX2Form1() == 5235, "dup_x2 form 1 (all cat-1)");
        check(StackDupXOps.dupX2Form2() == 717, "dup_x2 form 2 (long below, int top)");
        check(StackDupXOps.dup2X1Form1() == 35235, "dup2_x1 form 1 (all cat-1)");
        check(StackDupXOps.dup2X1Form2() == 171, "dup2_x1 form 2 (long top, int below)");
        check(StackDupXOps.dup2X2Form1() == 452345, "dup2_x2 form 1 (all cat-1)");
        check(StackDupXOps.dup2X2Form2() == 1231, "dup2_x2 form 2 (long top, two ints below)");
        check(StackDupXOps.dup2X2Form3() == 25125, "dup2_x2 form 3 (long below, two ints top)");
        check(StackDupXOps.dup2X2Form4() == 313, "dup2_x2 form 4 (both double)");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
