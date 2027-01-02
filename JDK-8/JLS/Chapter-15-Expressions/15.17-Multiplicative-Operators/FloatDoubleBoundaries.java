/*
 * @test
 * @summary JLS 15.17/15.18/15.4 (Java SE 8): floating-point arithmetic at the
 *          IEEE 754 boundaries.  NaN propagates through operations, division by
 *          zero yields a signed infinity, 0.0/0.0 and 0.0*Inf yield NaN, and
 *          -0.0 is numerically equal to 0.0 yet has a distinct sign.  Special
 *          values are held in non-final locals or passed through parameters so
 *          javac cannot constant-fold the operations (JLS 15.28).
 * @run main FloatDoubleBoundaries
 */

public class FloatDoubleBoundaries {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static double div(double a, double b) { return a / b; }
    static double mul(double a, double b) { return a * b; }
    static float fdiv(float a, float b) { return a / b; }

    public static void main(String[] args) {
        // Non-final locals are not constant variables, so the comparisons are
        // evaluated at run time rather than folded by javac.
        double nan = Double.NaN;
        double inf = Double.POSITIVE_INFINITY;
        double pz = 0.0, nz = -0.0;
        check(Double.isNaN(nan + 1.0), "NaN + 1 == NaN");
        check(Double.isNaN(nan * 0.0), "NaN * 0 == NaN");
        check(Double.isNaN(nan - nan), "NaN - NaN == NaN");
        check(Double.isNaN(mul(pz, inf)), "0 * Inf == NaN");
        check(Double.isNaN(inf - inf), "Inf - Inf == NaN");

        check(div(1.0, pz) == inf, "1.0/0.0 == +Inf");
        check(div(-1.0, pz) == -inf, "-1.0/0.0 == -Inf");
        check(Double.isNaN(div(pz, pz)), "0.0/0.0 == NaN");

        check(pz == nz, "0.0 == -0.0");
        check(Double.doubleToLongBits(pz) != Double.doubleToLongBits(nz), "-0.0 has distinct bits");
        check(div(1.0, nz) == -inf, "1.0/-0.0 == -Inf");
        check(div(1.0, pz) == inf, "1.0/0.0 == +Inf");

        check(mul(Double.MAX_VALUE, 2.0) == inf, "MAX_VALUE*2 == +Inf");
        check(mul(-Double.MAX_VALUE, 2.0) == -inf, "-MAX_VALUE*2 == -Inf");

        float fnan = Float.NaN;
        float finf = Float.POSITIVE_INFINITY;
        float fpz = 0.0f, fnz = -0.0f;
        check(Float.isNaN(fnan), "float NaN");
        check(fdiv(1.0f, fpz) == finf, "1.0f/0.0f == +Inf");
        check(fdiv(1.0f, fnz) == Float.NEGATIVE_INFINITY, "1.0f/-0.0f == -Inf");
        check(fnz == fpz, "float -0.0 == 0.0");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
