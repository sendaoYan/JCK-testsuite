/*
 * @test
 * @summary JLS 15.21.2/15.21.3: if both operands of == or != are Boolean,
 *          reference equality is performed; if only one is Boolean and the
 *          other is boolean, unboxing conversion is applied and boolean
 *          equality is performed. A null Boolean unboxed for comparison with
 *          a boolean throws NullPointerException. For booleans, != is
 *          equivalent to ^. Floating-point equality follows IEEE 754:
 *          infinities compare equal to themselves, +Inf != -Inf, and 1 == 1.0.
 * @run main BooleanEqualitySemantics
 */

public class BooleanEqualitySemantics {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    @SuppressWarnings({"deprecation", "removal"})
    public static void main(String[] args) {
        Boolean a = new Boolean(true);
        Boolean b = new Boolean(true);
        check(!(a == b), "two distinct Boolean objects are not reference-equal");
        check(a != b, "two distinct Boolean objects are != reference-wise");
        check(a != Boolean.TRUE, "new Boolean(true) is a fresh object");
        check(Boolean.valueOf(true) == Boolean.TRUE, "Boolean.valueOf returns the cached instance");

        check(Boolean.TRUE == true, "Boolean == boolean unboxes");
        check(Boolean.FALSE == false, "Boolean.FALSE == false unboxes");
        check(Boolean.TRUE != Boolean.FALSE, "Boolean != Boolean is reference inequality");
        check(Boolean.TRUE != false, "Boolean != boolean unboxes");

        boolean npe = false;
        try {
            Boolean nil = null;
            boolean r = (nil == false);
        } catch (NullPointerException e) {
            npe = true;
        }
        check(npe, "unboxing null Boolean for == boolean throws NPE");

        check(Double.POSITIVE_INFINITY == Double.POSITIVE_INFINITY, "+Inf == +Inf");
        check(Double.POSITIVE_INFINITY != Double.NEGATIVE_INFINITY, "+Inf != -Inf");
        check(1 == 1.0, "1 == 1.0 numeric promotion");

        for (boolean p : new boolean[] { true, false }) {
            for (boolean q : new boolean[] { true, false }) {
                check((p != q) == (p ^ q), "!= equivalent to ^ for " + p + "," + q);
            }
        }
        System.out.println("PASS (" + passed + " assertions)");
    }
}
