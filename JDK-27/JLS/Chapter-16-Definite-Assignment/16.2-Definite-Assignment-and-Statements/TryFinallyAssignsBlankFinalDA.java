/*
 * @test
 * @summary JLS 16.2.15: a try statement with a finally block definitely assigns
 *          V after the statement if V is definitely assigned after the finally
 *          block, even when the try block does not assign it.
 * @run main TryFinallyAssignsBlankFinalDA
 */

public class TryFinallyAssignsBlankFinalDA {
    public static void main(String[] args) {
        final int k;
        try {
            // k is not assigned in the try block
        } finally {
            k = 1;
        }
        if (k != 1) throw new AssertionError("k == " + k);
        System.out.println("PASS");
    }
}
