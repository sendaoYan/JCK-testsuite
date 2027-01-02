/*
 * @test
 * @summary JLS 15.17.3: floating-point remainder % follows the fmod
 *          semantics of Example 15.17.3-2. The result has the sign of the
 *          dividend; if the dividend is infinite or the divisor is zero the
 *          result is NaN (no exception); if the dividend is finite and the
 *          divisor infinite the result is the dividend; if the dividend is
 *          zero the result is the dividend; the sign of -0.0 is preserved.
 * @run main FloatRemainder
 */

public class FloatRemainder {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    // Method calls keep the operations from being constant-folded.
    static double d(double a, double b) { return a % b; }
    static float f(float a, float b) { return a % b; }

    public static void main(String[] args) {
        double inf = Double.POSITIVE_INFINITY;
        double nan = Double.NaN;

        check(d(5.0, 3.0) == 2.0, "5.0 % 3.0 == 2.0");
        check(d(-5.0, 3.0) == -2.0, "-5.0 % 3.0 == -2.0 (sign of dividend)");
        check(d(5.0, -3.0) == 2.0, "5.0 % -3.0 == 2.0 (sign of dividend)");
        check(d(-5.0, -3.0) == -2.0, "-5.0 % -3.0 == -2.0");
        check(d(5.5, 2.5) == 0.5, "5.5 % 2.5 == 0.5");

        check(Double.isNaN(d(inf, 3.0)), "Inf % 3 == NaN");
        check(Double.isNaN(d(-inf, 3.0)), "-Inf % 3 == NaN");
        check(d(5.0, inf) == 5.0, "5.0 % Inf == 5.0");
        check(d(-5.0, inf) == -5.0, "-5.0 % Inf == -5.0");
        check(Double.isNaN(d(5.0, 0.0)), "5.0 % 0.0 == NaN (no exception)");
        check(Double.isNaN(d(5.0, -0.0)), "5.0 % -0.0 == NaN");
        check(Double.isNaN(d(nan, 3.0)), "NaN % 3 == NaN");
        check(Double.isNaN(d(3.0, nan)), "3 % NaN == NaN");

        check(d(0.0, 3.0) == 0.0
                && Double.doubleToRawLongBits(d(0.0, 3.0)) == 0L,
                "0.0 % 3.0 == +0.0");
        check(Double.doubleToRawLongBits(d(-0.0, 3.0))
                == Double.doubleToRawLongBits(-0.0),
                "-0.0 % 3.0 == -0.0 (bits preserved)");

        float finf = Float.POSITIVE_INFINITY;
        check(f(5.0f, 3.0f) == 2.0f, "5.0f % 3.0f == 2.0f");
        check(f(-5.0f, 3.0f) == -2.0f, "-5.0f % 3.0f == -2.0f");
        check(f(5.0f, -3.0f) == 2.0f, "5.0f % -3.0f == 2.0f");
        check(f(-5.0f, -3.0f) == -2.0f, "-5.0f % -3.0f == -2.0f");
        check(f(5.5f, 2.5f) == 0.5f, "5.5f % 2.5f == 0.5f");
        check(Float.isNaN(f(finf, 3.0f)), "Inf % 3 == NaN (float)");
        check(f(5.0f, finf) == 5.0f, "5.0f % Inf == 5.0f");
        check(Float.isNaN(f(5.0f, 0.0f)), "5.0f % 0.0f == NaN (no exception)");
        check(Float.isNaN(f(Float.NaN, 3.0f)), "NaN % 3 == NaN (float)");
        check(Float.floatToRawIntBits(f(-0.0f, 3.0f))
                == Float.floatToRawIntBits(-0.0f),
                "-0.0f % 3.0f == -0.0f");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
