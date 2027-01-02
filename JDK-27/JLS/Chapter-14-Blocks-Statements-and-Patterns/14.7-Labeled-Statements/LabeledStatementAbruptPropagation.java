/*
 * @test
 * @summary JLS 14.7: if the contained statement of a labeled statement
 *          completes abruptly for a reason other than a break with that label,
 *          the labeled statement completes abruptly for the same reason.
 * @run main LabeledStatementAbruptPropagation
 */

public class LabeledStatementAbruptPropagation {
    public static void main(String[] args) {
        try {
            l: {
                throw new IllegalStateException("x");
            }
        } catch (IllegalStateException e) {
            if (!"x".equals(e.getMessage()))
                throw new AssertionError("message: " + e.getMessage());
        }
        System.out.println("PASS");
    }
}
