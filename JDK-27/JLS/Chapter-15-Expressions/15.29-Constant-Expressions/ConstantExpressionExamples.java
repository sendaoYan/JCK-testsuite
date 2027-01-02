/*
 * @test
 * @summary JLS 15.29 (Example 15.29-1): constant expressions include
 *          (short)(1*2*3*4*5*6), Integer.MAX_VALUE / 2, 2.0 * Math.PI, and
 *          "The integer " + Long.MAX_VALUE + " is mighty big."; a constant
 *          expression may narrow in an assignment context (byte b = 1 + 2),
 *          is interned when of type String, and is usable as a case label
 *          (including (short)720).
 * @run main ConstantExpressionExamples
 */

public class ConstantExpressionExamples {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final int HALF = Integer.MAX_VALUE / 2;
    static final double PI2 = 2.0 * Math.PI;
    static final String S1 = "The integer " + Long.MAX_VALUE + " is mighty big.";
    static final String S2 = "The integer " + Long.MAX_VALUE + " is mighty big.";

    public static void main(String[] args) {
        short s = (short) (1 * 2 * 3 * 4 * 5 * 6);
        check(s == 720, "(short)(1*2*3*4*5*6) == 720");
        byte b = 1 + 2;
        check(b == 3, "byte b = 1 + 2 narrows a constant expression");

        check(HALF == 1073741823, "Integer.MAX_VALUE / 2 is a constant expression");
        check(PI2 == 2.0 * Math.PI, "2.0 * Math.PI is a constant expression");

        check(S1 == S2, "constant String concatenation is interned");
        check(S1.equals("The integer 9223372036854775807 is mighty big."),
                "Example 15.29-1 string value");

        int r = 0;
        switch (720) {
            case (short) 720: r = 1; break;
            default: r = 2;
        }
        check(r == 1, "case (short)720 is a constant expression");

        final int y = 1;   // final local initialized with a constant expression
        int q = 0;
        switch (1) {
            case y: q = 1; break;
            default: q = 2;
        }
        check(q == 1, "final constant variable usable as a case label");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
