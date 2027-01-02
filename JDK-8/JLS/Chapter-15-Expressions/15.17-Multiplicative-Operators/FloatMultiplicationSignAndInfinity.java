/*
 * @test
 * @summary JLS 15.17.1 (Java SE 8): the sign of a floating-point product is
 *          positive if both operands have the same sign and negative if they
 *          have different signs; multiplication of an infinity by a finite
 *          value results in a signed infinity with that sign; infinity times
 *          zero is NaN.
 * @run main FloatMultiplicationSignAndInfinity
 */

public class FloatMultiplicationSignAndInfinity {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static double mul(double a, double b) { return a * b; }
    static float fmul(float a, float b) { return a * b; }
    static long bits(double v) { return Double.doubleToRawLongBits(v); }
    static int fbits(float v) { return Float.floatToRawIntBits(v); }

    public static void main(String[] args) {
        double inf = Double.POSITIVE_INFINITY;
        double ninf = Double.NEGATIVE_INFINITY;

        check(mul(inf, -2.0) == ninf, "+Inf * -2.0 == -Inf");
        check(mul(-inf, 2.0) == ninf, "-Inf * 2.0 == -Inf");
        check(mul(-inf, -2.0) == inf, "-Inf * -2.0 == +Inf");
        check(mul(inf, 2.0) == inf, "+Inf * 2.0 == +Inf");
        check(Double.isNaN(mul(inf, 0.0)), "+Inf * 0.0 == NaN");

        check(mul(-3.0, 2.0) == -6.0, "-3.0 * 2.0 == -6.0 (different signs -> negative)");
        check(mul(3.0, -2.0) == -6.0, "3.0 * -2.0 == -6.0");
        check(mul(-3.0, -2.0) == 6.0, "-3.0 * -2.0 == 6.0 (same signs -> positive)");
        check(mul(3.0, 2.0) == 6.0, "3.0 * 2.0 == 6.0");

        double nz = mul(-0.0, 1.0);
        check(bits(nz) == bits(-0.0), "-0.0 * 1.0 == -0.0");
        double pz = mul(-0.0, -1.0);
        check(bits(pz) == 0L, "-0.0 * -1.0 == +0.0");

        float finf = Float.POSITIVE_INFINITY;
        float fninf = Float.NEGATIVE_INFINITY;
        check(fmul(finf, -2.0f) == fninf, "float +Inf * -2.0f == -Inf");
        check(fmul(-3.0f, 2.0f) == -6.0f, "float -3.0f * 2.0f == -6.0f");
        check(fbits(fmul(-0.0f, 1.0f)) == fbits(-0.0f), "float -0.0f * 1.0f == -0.0f");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
