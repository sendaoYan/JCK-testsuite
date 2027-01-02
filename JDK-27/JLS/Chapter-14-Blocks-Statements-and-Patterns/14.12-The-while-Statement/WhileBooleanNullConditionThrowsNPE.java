/*
 * @test
 * @summary JLS 14.12: a Boolean condition is unboxed; if the condition is null,
 *          unboxing completes abruptly with NullPointerException and the while
 *          statement completes abruptly for the same reason.
 * @run main WhileBooleanNullConditionThrowsNPE
 */

public class WhileBooleanNullConditionThrowsNPE {
    public static void main(String[] args) {
        Boolean b = null;
        try {
            while (b) { }
            throw new AssertionError("expected NullPointerException");
        } catch (NullPointerException e) {
            // expected
        }
        System.out.println("PASS");
    }
}
