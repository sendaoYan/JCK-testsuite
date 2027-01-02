/*
 * @test
 * @summary JVMS 2.3.2 (Java SE 8): float and double values are elements of
 *          the IEEE 754 float/double value sets, which include positive and
 *          negative zero, positive and negative infinity, NaN and denormalized
 *          values.  NaNs are unordered, +0.0 and -0.0 compare equal but behave
 *          differently under division, the value sets are ordered from -inf
 *          to +inf, and every float value is exactly representable as a double.
 * @run main FloatingPointValueSetTest
 */

public class FloatingPointValueSetTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    // Route operands through methods so javac cannot constant-fold them.
    static float ff(float x) { return x; }
    static double fd(double x) { return x; }

    public static void main(String[] args) {
        // NaNs are unordered: all numerical comparisons are false.
        double nan = fd(Double.NaN);
        check(nan != nan, "NaN != NaN");
        check(!(nan < 1.0) && !(nan > 1.0) && !(nan <= 1.0) && !(nan >= 1.0),
                "NaN compares false against every ordering predicate");
        check(!(nan == 1.0) && nan != 1.0, "NaN == 1.0 is false and NaN != 1.0 is true");
        float fnan = ff(Float.NaN);
        check(fnan != fnan && !(fnan < 1.0f) && !(fnan >= 1.0f),
                "float NaN is unordered and unequal to itself");

        // Signed zeros compare equal but have distinct sign bits.
        double pz = fd(0.0), nz = fd(-0.0);
        check(pz == nz, "+0.0 == -0.0");
        check(Double.doubleToRawLongBits(pz) != Double.doubleToRawLongBits(nz),
                "+0.0 and -0.0 have different bit patterns");
        check(fd(1.0) / pz == Double.POSITIVE_INFINITY, "1.0/+0.0 is +Infinity");
        check(fd(1.0) / nz == Double.NEGATIVE_INFINITY, "1.0/-0.0 is -Infinity");
        float fpz = ff(0.0f), fnz = ff(-0.0f);
        check(fpz == fnz, "+0.0f == -0.0f");
        check(ff(1.0f) / fpz == Float.POSITIVE_INFINITY, "1.0f/+0.0f is +Infinity");
        check(ff(1.0f) / fnz == Float.NEGATIVE_INFINITY, "1.0f/-0.0f is -Infinity");

        // Ordering of the value set: -inf < negative finite < +-0 < positive
        // finite < +inf.
        double pinf = fd(Double.POSITIVE_INFINITY);
        double ninf = fd(Double.NEGATIVE_INFINITY);
        check(ninf < fd(-Double.MAX_VALUE) && fd(-Double.MAX_VALUE) < fd(-Double.MIN_VALUE)
                && fd(-Double.MIN_VALUE) < nz && pz < fd(Double.MIN_VALUE)
                && fd(Double.MIN_VALUE) < fd(Double.MAX_VALUE)
                && fd(Double.MAX_VALUE) < pinf,
                "double value set is ordered from -inf to +inf");
        check(fd(Double.MAX_VALUE) < pinf && fd(-Double.MAX_VALUE) > ninf,
                "finite extremes lie strictly between the infinities");
        check(ff(Float.MAX_VALUE) < Float.POSITIVE_INFINITY
                && -ff(Float.MAX_VALUE) > Float.NEGATIVE_INFINITY,
                "float finite extremes lie between the infinities");

        // Denormalized values and exact value-set parameters.
        check(Double.MIN_VALUE > 0.0, "Double.MIN_VALUE is positive");
        check(Double.MIN_VALUE == 0x1.0p-1074, "Double.MIN_VALUE is 2^-1074 (denormal)");
        check(Double.MIN_NORMAL == 0x1.0p-1022, "Double.MIN_NORMAL is 2^-1022");
        check(fd(Double.MIN_VALUE) / 2.0 == 0.0, "Double.MIN_VALUE/2 underflows to 0.0");
        check(fd(Double.MIN_NORMAL) / 2.0 > 0.0,
                "Double.MIN_NORMAL/2 is a positive denormal, not zero");
        check(Float.MIN_VALUE == 1.4e-45f, "Float.MIN_VALUE equals 1.4e-45f");
        check(Float.MIN_NORMAL == 0x1.0p-126f, "Float.MIN_NORMAL is 2^-126");
        check(ff(Float.MIN_VALUE) / 2.0f == 0.0f,
                "Float.MIN_VALUE/2 underflows to 0.0f");

        // Every float value is an exact double value.
        check((double) ff(Float.MAX_VALUE) == (double) Float.MAX_VALUE,
                "(double)Float.MAX_VALUE is exact");
        check((double) ff(Float.MIN_VALUE) == (double) Float.MIN_VALUE,
                "(double)Float.MIN_VALUE is exact");

        // Adjacent representable values: nextUp/nextDown cross into infinity
        // and out of zero.
        check(Math.nextUp(0.0) == Double.MIN_VALUE, "nextUp(0.0) is Double.MIN_VALUE");
        check(Math.nextUp(Double.MAX_VALUE) == Double.POSITIVE_INFINITY,
                "nextUp(Double.MAX_VALUE) is +Infinity");
        check(Math.nextDown(Double.POSITIVE_INFINITY) == Double.MAX_VALUE,
                "nextDown(+Infinity) is Double.MAX_VALUE");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
