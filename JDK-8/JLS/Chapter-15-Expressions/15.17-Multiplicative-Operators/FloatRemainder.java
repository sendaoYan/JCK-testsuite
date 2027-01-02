/*
 * @test
 * @summary JLS 15.17.3 (Java SE 8): floating-point remainder % follows the
 *          fmod-like semantics of Example 15.17.3-2. The result has the sign
 *          of the dividend; if the dividend is infinite or the divisor is zero
 *          the result is NaN and no exception is thrown; if the dividend is
 *          finite and the divisor infinite the result equals the dividend; if
 *          the dividend is zero the result equals the dividend (preserving the
 *          sign of zero).
 * @run main FloatRemainder
 */

public class FloatRemainder {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static double d(double a, double b) { return a % b; }
    static float f(float a, float b) { return a % b; }
    static long bits(double v) { return Double.doubleToRawLongBits(v); }
    static int fbits(float v) { return Float.floatToRawIntBits(v); }

    public static void main(String[] args) {
        double inf = Double.POSITIVE_INFINITY;
        double nan = Double.NaN;

        check(d(5.0, 3.0) == 2.0, "5.0 % 3.0 == 2.0");
        check(d(5.0, -3.0) == 2.0, "5.0 % -3.0 == 2.0 (sign of dividend)");
        check(d(-5.0, 3.0) == -2.0, "-5.0 % 3.0 == -2.0 (sign of dividend)");
        check(d(-5.0, -3.0) == -2.0, "-5.0 % -3.0 == -2.0");
        check(d(5.5, 2.5) == 0.5, "5.5 % 2.5 == 0.5");

        check(Double.isNaN(d(inf, 3.0)), "Inf % 3 == NaN");
        check(Double.isNaN(d(-inf, 3.0)), "-Inf % 3 == NaN");
        check(d(5.0, inf) == 5.0, "5.0 % Inf == 5.0");
        check(d(-5.0, inf) == -5.0, "-5.0 % Inf == -5.0");
        check(Double.isNaN(d(5.0, 0.0)), "5.0 % 0.0 == NaN (no exception)");
        check(Double.isNaN(d(5.0, -0.0)), "5.0 % -0.0 == NaN");
        check(Double.isNaN(d(inf, 0.0)), "Inf % 0.0 == NaN");
        check(Double.isNaN(d(nan, 3.0)), "NaN % 3 == NaN");
        check(Double.isNaN(d(3.0, nan)), "3 % NaN == NaN");

        double r0 = d(0.0, 3.0);
        check(r0 == 0.0 && bits(r0) == 0L, "0.0 % 3.0 == +0.0");
        double rnz = d(-0.0, 3.0);
        check(bits(rnz) == bits(-0.0), "-0.0 % 3.0 == -0.0 (sign preserved)");
        check(1.0 / r0 == Double.POSITIVE_INFINITY, "1.0 / (0.0 % 3.0) == +Inf");
        check(1.0 / rnz == Double.NEGATIVE_INFINITY, "1.0 / (-0.0 % 3.0) == -Inf");

        float finf = Float.POSITIVE_INFINITY;
        check(f(5.0f, 3.0f) == 2.0f, "5.0f % 3.0f == 2.0f");
        check(f(-5.0f, 3.0f) == -2.0f, "-5.0f % 3.0f == -2.0f");
        check(f(5.0f, -3.0f) == 2.0f, "5.0f % -3.0f == 2.0f");
        check(f(-5.0f, -3.0f) == -2.0f, "-5.0f % -3.0f == -2.0f");
        check(f(5.5f, 2.5f) == 0.5f, "5.5f % 2.5f == 0.5f");
        check(Float.isNaN(f(finf, 3.0f)), "float Inf % 3 == NaN");
        check(f(5.0f, finf) == 5.0f, "float 5.0f % Inf == 5.0f");
        check(Float.isNaN(f(5.0f, 0.0f)), "float 5.0f % 0.0f == NaN (no exception)");
        check(Float.isNaN(f(Float.NaN, 3.0f)), "float NaN % 3 == NaN");
        check(fbits(f(-0.0f, 3.0f)) == fbits(-0.0f), "float -0.0f % 3.0f == -0.0f");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
