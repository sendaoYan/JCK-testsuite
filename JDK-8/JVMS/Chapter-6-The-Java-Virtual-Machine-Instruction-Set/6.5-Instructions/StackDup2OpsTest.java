/*
 * @test
 * @summary JVMS 6.5: dup2/dup2_x1/dup2_x2 duplicate the top two operand-stack
 *          words (or one category-2 value) per the three documented forms.
 * @compile StackDup2Ops.jasm
 * @run main StackDup2OpsTest
 */

public class StackDup2OpsTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        // Expected values encode the resulting stack bottom-to-top as decimal
        // digits, so any wrong order or wrong duplicate fails.
        check(StackDup2Ops.dup2TwoInt() == 1212, "dup2 two ints: expected [1,2,1,2]");
        check(StackDup2Ops.dup2Long() == 11L, "dup2 one long: expected [1L,1L]");
        check(StackDup2Ops.dup2x1() == 23123, "dup2_x1 form 1: expected [2,3,1,2,3]");
        check(StackDup2Ops.dup2x2() == 341234, "dup2_x2 form 1: expected [3,4,1,2,3,4]");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
