/*
 * @test
 * @summary JLS 14.10: if evaluation of Expression2 of an assert statement
 *          completes abruptly, the assert statement completes abruptly for the
 *          same reason (rather than throwing AssertionError).
 * @run main/othervm -ea AssertAbruptCompletionPropagates
 */

public class AssertAbruptCompletionPropagates {
    static String boom() {
        throw new IllegalStateException("detail-boom");
    }

    static boolean condBoom() {
        throw new IllegalArgumentException("cond-boom");
    }

    public static void main(String[] args) {
        try {
            assert false : boom();
            throw new AssertionError("expected IllegalStateException");
        } catch (IllegalStateException e) {
            if (!"detail-boom".equals(e.getMessage()))
                throw new AssertionError("Expression2 message: " + e.getMessage());
        }
        try {
            assert condBoom();
            throw new AssertionError("expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            if (!"cond-boom".equals(e.getMessage()))
                throw new AssertionError("Expression1 message: " + e.getMessage());
        }
        System.out.println("PASS");
    }
}
