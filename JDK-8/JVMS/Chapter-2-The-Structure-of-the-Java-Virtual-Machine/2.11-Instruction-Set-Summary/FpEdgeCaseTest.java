/*
 * @test
 * @summary JVMS 2.11.3 (Java SE 8): floating-point arithmetic follows IEEE 754
 *          -- any operation with a NaN operand produces NaN, overflow produces
 *          a signed infinity, underflow produces a denormalized value or a
 *          signed zero, results are rounded to nearest with ties to even, and
 *          remainder (frem/drem) has the IEEE 754 edge cases for zero,
 *          infinity and NaN.
 * @run main FpEdgeCaseTest
 */

public class FpEdgeCaseTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    // Route operands through methods so javac cannot constant-fold them.
    static double add(double a, double b) { return a + b; }
    static double mul(double a, double b) { return a * b; }
    static double div(double a, double b) { return a / b; }
    static double rem(double a, double b) { return a % b; }
    static float fadd(float a, float b) { return a + b; }
    static float fmul(float a, float b) { return a * b; }

    public static void main(String[] args) {
        double nan = div(0.0, 0.0);

        // All numeric operations with NaN produce NaN.
        check(Double.isNaN(add(nan, 1.0)), "NaN + 1.0 is NaN");
        check(Double.isNaN(add(1.0, nan)), "1.0 + NaN is NaN");
        check(Double.isNaN(mul(1.0, nan)), "1.0 * NaN is NaN");
        check(Double.isNaN(div(nan, 0.0)), "NaN / 0.0 is NaN");
        check(Double.isNaN(rem(nan, 2.0)), "NaN % 2.0 is NaN");
        check(Double.isNaN(Math.sqrt(-1.0)), "sqrt(-1.0) is NaN");
        float fnan = fadd(Float.NaN, 1.0f);
        check(Float.isNaN(fnan), "float NaN + 1.0f is NaN");

        // Overflow produces a signed infinity.
        double max = Double.MAX_VALUE;
        check(mul(max, 2.0) == Double.POSITIVE_INFINITY,
                "MAX_VALUE * 2 overflows to +Infinity");
        check(mul(mul(max, -1.0), 2.0) == Double.NEGATIVE_INFINITY,
                "-MAX_VALUE * 2 overflows to -Infinity");
        check(add(max, max) == Double.POSITIVE_INFINITY,
                "MAX_VALUE + MAX_VALUE overflows to +Infinity");
        check(mul(-max, 2.0) == Double.NEGATIVE_INFINITY,
                "-MAX_VALUE * 2 overflows to -Infinity");
        float fmax = Float.MAX_VALUE;
        check(fmul(fmax, 2.0f) == Float.POSITIVE_INFINITY,
                "float MAX_VALUE * 2 overflows to +Infinity");

        // Underflow produces a denormalized value or a signed zero.
        double min = Double.MIN_VALUE;
        check(div(min, 2.0) == 0.0, "MIN_VALUE / 2 underflows to +0.0");
        double negZero = div(-min, 2.0);
        check(negZero == 0.0, "underflow of negative value is zero");
        check(Double.doubleToRawLongBits(negZero)
                == Double.doubleToRawLongBits(-0.0),
                "underflow of negative value is -0.0");
        check(div(1.0, negZero) == Double.NEGATIVE_INFINITY,
                "1.0 / (-MIN_VALUE/2) is -Infinity");
        check(div(Double.MIN_NORMAL, 2.0) > 0.0,
                "MIN_NORMAL / 2 is a positive denormal, not zero");

        // Round to nearest, ties to even.
        double halfUlp = Math.scalb(1.0, -53);
        check(add(1.0, halfUlp) == 1.0,
                "1.0 + 2^-53 ties to even and stays 1.0");
        check(add(1.0, Math.scalb(1.0, -52)) > 1.0,
                "1.0 + 2^-52 rounds up to nextUp(1.0)");
        check(add(1.0, Math.scalb(1.0, -52)) == Math.nextUp(1.0),
                "1.0 + 2^-52 equals nextUp(1.0)");

        // Remainder edge cases.
        check(Double.isNaN(rem(5.0, 0.0)), "5.0 % 0.0 is NaN");
        check(rem(5.0, Double.POSITIVE_INFINITY) == 5.0,
                "5.0 % +Infinity is 5.0");
        check(rem(5.0, Double.NEGATIVE_INFINITY) == 5.0,
                "5.0 % -Infinity is 5.0");
        check(Double.isNaN(rem(Double.POSITIVE_INFINITY, 2.0)),
                "+Infinity % 2.0 is NaN");
        check(Double.isNaN(rem(Double.NEGATIVE_INFINITY, 2.0)),
                "-Infinity % 2.0 is NaN");
        check(rem(-5.0, 2.0) == -1.0, "-5.0 % 2.0 is -1.0 (sign of dividend)");
        check(Double.isNaN(div(0.0, 0.0)), "0.0 / 0.0 is NaN");
        check(div(1.0, 0.0) == Double.POSITIVE_INFINITY,
                "1.0 / 0.0 is +Infinity");
        check(div(-1.0, 0.0) == Double.NEGATIVE_INFINITY,
                "-1.0 / 0.0 is -Infinity");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
