/*
 * @test
 * @summary JLS 5.7: an expression of the null type may be converted to any
 *          reference type in a testing context; null instanceof String is
 *          therefore legal and evaluates to false.
 * @run main NullTypeInTestingContext
 */

public class NullTypeInTestingContext {
    public static void main(String[] args) {
        boolean r = null instanceof String s;
        if (r) throw new AssertionError("null must not match String");
        // s is not definitely matched when true, so only the boolean result is used.

        Object o = null;
        if (o instanceof String s2) {
            throw new AssertionError("null object must not match");
        }

        System.out.println("PASS");
    }
}
