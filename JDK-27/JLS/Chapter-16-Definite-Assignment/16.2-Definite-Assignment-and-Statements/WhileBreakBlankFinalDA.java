/*
 * @test
 * @summary JLS 16.2.10 / 16.2.13: assigning a blank final local in the body of
 *          a while loop is accepted when every path to the assignment leaves
 *          the loop via break (a break makes the variable vacuously definitely
 *          unassigned before the condition again); the variable is not
 *          definitely assigned after the loop because the condition may be
 *          false.
 * @run main WhileBreakBlankFinalDA
 */

public class WhileBreakBlankFinalDA {
    public static void main(String[] args) {
        final int k;
        boolean b = false;
        int count = 0;
        while (b) {
            k = 1;
            count++;
            break;
        }
        // k is intentionally not read here: after a while whose condition may
        // be false, k is not definitely assigned (JLS 16.2.10).
        if (count != 0) throw new AssertionError("loop body must not run");
        System.out.println("PASS");
    }
}
