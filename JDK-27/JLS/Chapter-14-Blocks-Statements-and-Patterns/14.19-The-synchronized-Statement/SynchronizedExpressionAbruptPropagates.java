/*
 * @test
 * @summary JLS 14.19: if evaluation of the Expression of a synchronized
 *          statement completes abruptly, the synchronized statement completes
 *          abruptly for the same reason.
 * @run main SynchronizedExpressionAbruptPropagates
 */

public class SynchronizedExpressionAbruptPropagates {
    static Object boom() {
        throw new IllegalStateException("expr");
    }

    public static void main(String[] args) {
        try {
            synchronized (boom()) { }
            throw new AssertionError("expected IllegalStateException");
        } catch (IllegalStateException e) {
            if (!"expr".equals(e.getMessage()))
                throw new AssertionError("message: " + e.getMessage());
        }
        System.out.println("PASS");
    }
}
