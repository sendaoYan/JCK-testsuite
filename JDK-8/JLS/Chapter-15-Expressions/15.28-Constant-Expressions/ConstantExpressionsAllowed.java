/*
 * @test
 * @summary JLS 15.28 (Java SE 8): a constant expression is composed only of
 *          primitive/String literals, casts to primitive types and String,
 *          + - ~ !, arithmetic, shift, relational, equality, bitwise,
 *          logical, ternary and parenthesized operators, and constant
 *          variables; String constant expressions are interned, and constant
 *          expressions are always FP-strict (Example 15.28-1).
 * @run main ConstantExpressionsAllowed
 */

public class ConstantExpressionsAllowed {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final short SH = (short) (1 * 2 * 3 * 4 * 5 * 6);
    static final boolean FB = (1 < 2) ? true : false;
    static final int MAX_HALF = Integer.MAX_VALUE / 2;
    static final double TWO_PI = 2.0 * Math.PI;
    static final String MSG = "The integer " + Long.MAX_VALUE + " is mighty big.";
    static final double OVERFLOW = 4.0 * 8e307 * 0.5;
    static final char CH = (char) 65;
    static final int OPS = ~1 + (1 << 2) + (5 & 3) + (5 | 2) + (5 ^ 1)
            + (3 >= 3 ? 1 : 0) + (1 == 1 ? 1 : 0);

    public static void main(String[] args) {
        // String constants are interned; non-constant concatenation is not.
        check(("a" + "b") == "ab", "constant String expression is interned");
        String s = "a";
        check((s + "b") != "ab", "non-constant concatenation is a new String");

        check(SH == 720, "(short)(1*2*3*4*5*6) == 720");
        check(FB, "(1 < 2) ? true : false is a constant expression");
        check(MAX_HALF == 1073741823, "Integer.MAX_VALUE / 2");
        check(TWO_PI == 6.283185307179586, "2.0 * Math.PI");
        check(MSG.equals("The integer 9223372036854775807 is mighty big."), "constant String concatenation");
        check(OVERFLOW == Double.POSITIVE_INFINITY, "constant expression is always FP-strict (overflows)");
        check(CH == 'A', "cast to primitive type");
        check(("x" == (String) "x"), "cast to type String");
        check(OPS == 16, "unary, shift, bitwise, relational and ternary operators: " + OPS);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
