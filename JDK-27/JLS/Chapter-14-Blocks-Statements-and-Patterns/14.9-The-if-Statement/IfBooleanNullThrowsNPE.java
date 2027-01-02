/*
 * @test
 * @summary JLS 14.9.1 / 14.9.2: a Boolean condition of an if statement is
 *          unboxed; if it is null, unboxing throws NullPointerException and the
 *          if statement completes abruptly for the same reason.
 * @run main IfBooleanNullThrowsNPE
 */

public class IfBooleanNullThrowsNPE {
    public static void main(String[] args) {
        Boolean b = null;
        try {
            if (b) { }
            throw new AssertionError("expected NullPointerException");
        } catch (NullPointerException e) {
            // expected
        }
        try {
            if (b) { } else { }
            throw new AssertionError("expected NullPointerException");
        } catch (NullPointerException e) {
            // expected
        }
        System.out.println("PASS");
    }
}
