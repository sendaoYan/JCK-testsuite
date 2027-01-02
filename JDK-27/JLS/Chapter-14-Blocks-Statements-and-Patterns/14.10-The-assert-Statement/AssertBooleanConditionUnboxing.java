/*
 * @test
 * @summary JLS 14.10: when assertions are enabled, Expression1 of an assert
 *          statement is evaluated; if its type is Boolean it is subjected to
 *          unboxing conversion, so a null Boolean throws NullPointerException
 *          rather than AssertionError.
 * @run main/othervm -ea AssertBooleanConditionUnboxing
 */

public class AssertBooleanConditionUnboxing {
    public static void main(String[] args) {
        assert Boolean.TRUE;

        try {
            assert Boolean.FALSE;
            throw new AssertionError("expected AssertionError");
        } catch (AssertionError e) {
            // expected: false Boolean unboxes to false
        }

        Boolean b = null;
        try {
            assert b;
            throw new AssertionError("expected NullPointerException");
        } catch (NullPointerException e) {
            // expected: unboxing null completes abruptly with NullPointerException
        }
        System.out.println("PASS");
    }
}
