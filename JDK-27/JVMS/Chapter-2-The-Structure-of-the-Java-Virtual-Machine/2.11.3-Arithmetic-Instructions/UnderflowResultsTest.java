/*
 * @test
 * @summary JVMS 2.11.3: floating-point operations do not indicate overflow or
 *          underflow.  An operation that underflows produces a subnormal
 *          value or a signed zero.  Inputs are passed through method
 *          parameters so javac cannot constant-fold the operations.
 * @run main UnderflowResultsTest
 */

public class UnderflowResultsTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static double dmul(double a, double b) { return a * b; }
    static double ddiv(double a, double b) { return a / b; }
    static float fmul(float a, float b) { return a * b; }
    static float fdiv(float a, float b) { return a / b; }

    public static void main(String[] args) {
        // double: subnormal result from underflow.
        double dsub = dmul(Double.MIN_NORMAL, 0.5);
        check(dsub > 0.0 && dsub < Double.MIN_NORMAL, "MIN_NORMAL * 0.5 is subnormal");
        check(Math.getExponent(dsub) == -1023, "subnormal double has exponent -1023");
        check(Double.doubleToRawLongBits(dsub) == 0x0008000000000000L,
                "MIN_NORMAL * 0.5 is the subnormal 0x0008000000000000");
        double dsub2 = ddiv(Double.MIN_NORMAL, 2.0);
        check(dsub2 == dsub, "MIN_NORMAL / 2 equals MIN_NORMAL * 0.5");

        // double: underflow to signed zero.
        double dzero = dmul(Double.MIN_VALUE, 0.5);
        check(dzero == 0.0 && Double.doubleToRawLongBits(dzero) == 0L,
                "MIN_VALUE * 0.5 underflows to +0.0");
        check(1.0 / dzero == Double.POSITIVE_INFINITY, "1.0 / +0.0 == +Inf");
        double dnegzero = dmul(-Double.MIN_VALUE, 0.5);
        check(dnegzero == 0.0 && Double.doubleToRawLongBits(dnegzero) == Long.MIN_VALUE,
                "-MIN_VALUE * 0.5 underflows to -0.0");
        check(1.0 / dnegzero == Double.NEGATIVE_INFINITY, "1.0 / -0.0 == -Inf");

        // float: subnormal result from underflow.
        float fsub = fmul(Float.MIN_NORMAL, 0.5f);
        check(fsub > 0.0f && fsub < Float.MIN_NORMAL, "float MIN_NORMAL * 0.5f is subnormal");
        check(Math.getExponent(fsub) == -127, "subnormal float has exponent -127");
        check(Float.floatToRawIntBits(fsub) == 0x00400000,
                "Float.MIN_NORMAL * 0.5f is the subnormal 0x00400000");
        check(fdiv(Float.MIN_NORMAL, 2.0f) == fsub, "float MIN_NORMAL / 2 == * 0.5f");

        // float: underflow to signed zero.
        float fzero = fmul(Float.MIN_VALUE, 0.5f);
        check(fzero == 0.0f && Float.floatToRawIntBits(fzero) == 0,
                "Float.MIN_VALUE * 0.5f underflows to +0.0f");
        check(1.0f / fzero == Float.POSITIVE_INFINITY, "1.0f / +0.0f == +Inf");
        float fnegzero = fmul(-Float.MIN_VALUE, 0.5f);
        check(fnegzero == 0.0f && Float.floatToRawIntBits(fnegzero) == 0x80000000,
                "-Float.MIN_VALUE * 0.5f underflows to -0.0f");
        check(1.0f / fnegzero == Float.NEGATIVE_INFINITY, "1.0f / -0.0f == -Inf");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
