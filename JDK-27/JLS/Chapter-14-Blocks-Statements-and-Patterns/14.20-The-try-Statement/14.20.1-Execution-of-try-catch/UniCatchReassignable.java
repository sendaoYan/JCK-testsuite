/*
 * @test
 * @summary JLS 14.20: an exception parameter of a uni-catch clause is not
 *          implicitly final and may be reassigned within the catch block.
 * @run main UniCatchReassignable
 */

public class UniCatchReassignable {
    public static void main(String[] args) {
        try {
            throw new IllegalStateException("orig");
        } catch (RuntimeException e) {
            e = new RuntimeException("replaced");
            if (!"replaced".equals(e.getMessage()))
                throw new AssertionError("message: " + e.getMessage());
        }
        System.out.println("PASS");
    }
}
