/*
 * @test
 * @summary JVMS 2.3.2 / Table 2.3.2-A: float and double follow IEEE 754
 *          binary32/binary64 with N=24/53, K=8/11, Emax=127/1023 and
 *          Emin=-126/-1022.  The extreme values have the specified bit
 *          patterns, non-NaN values are ordered, invalid operations produce
 *          NaN, and intBitsToFloat/longBitsToDouble create NaN bit patterns
 *          that floatToRawIntBits/doubleToRawLongBits inspect.
 * @run main FloatingPointTableParametersTest
 */

public class FloatingPointTableParametersTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    // Route operands through parameters so javac does not constant-fold.
    static double ddiv(double a, double b) { return a / b; }
    static double dsub(double a, double b) { return a - b; }
    static double dmul(double a, double b) { return a * b; }
    static float fdiv(float a, float b) { return a / b; }
    static float fsub(float a, float b) { return a - b; }
    static float fmul(float a, float b) { return a * b; }
    static float fadd(float a, float b) { return a + b; }

    public static void main(String[] args) {
        // (a) bit patterns of extreme values.
        check(Float.floatToRawIntBits(Float.MAX_VALUE) == 0x7f7fffff,
                "Float.MAX_VALUE bits 0x7f7fffff");
        check(Double.doubleToRawLongBits(Double.MAX_VALUE) == 0x7fefffffffffffffL,
                "Double.MAX_VALUE bits 0x7fefffffffffffff");
        check(Float.floatToRawIntBits(Float.MIN_NORMAL) == 0x00800000,
                "Float.MIN_NORMAL bits 0x00800000");
        check(Double.doubleToRawLongBits(Double.MIN_NORMAL) == 0x0010000000000000L,
                "Double.MIN_NORMAL bits 0x0010000000000000");
        check(Float.floatToRawIntBits(Float.MIN_VALUE) == 0x00000001,
                "Float.MIN_VALUE bits 0x00000001");
        check(Double.doubleToRawLongBits(Double.MIN_VALUE) == 1L,
                "Double.MIN_VALUE bits 0x1");
        check(Float.floatToRawIntBits(Float.POSITIVE_INFINITY) == 0x7f800000,
                "+Inf float bits 0x7f800000");
        check(Float.floatToRawIntBits(Float.NEGATIVE_INFINITY) == 0xff800000,
                "-Inf float bits 0xff800000");
        check(Double.doubleToRawLongBits(Double.POSITIVE_INFINITY) == 0x7ff0000000000000L,
                "+Inf double bits 0x7ff0000000000000");
        check(Double.doubleToRawLongBits(Double.NEGATIVE_INFINITY) == 0xfff0000000000000L,
                "-Inf double bits 0xfff0000000000000");

        // Table 2.3.2-A parameters N=24/53 and Emin/Emax.
        check(Math.getExponent(Float.MIN_NORMAL) == -126, "float Emin = -126");
        check(Math.getExponent(Float.MAX_VALUE) == 127, "float Emax = 127");
        check(Math.getExponent(Double.MIN_NORMAL) == -1022, "double Emin = -1022");
        check(Math.getExponent(Double.MAX_VALUE) == 1023, "double Emax = 1023");
        // (b) Subnormal values: Math.getExponent reports Emin-1 for subnormals,
        // while the smallest subnormal is 2^(Emin-(N-1)).
        check(Math.getExponent(Float.MIN_VALUE) == -127,
                "Math.getExponent(Float.MIN_VALUE) == Float.MIN_EXPONENT - 1");
        check(Math.getExponent(Double.MIN_VALUE) == -1023,
                "Math.getExponent(Double.MIN_VALUE) == Double.MIN_EXPONENT - 1");
        check(Math.scalb(1.0f, -149) == Float.MIN_VALUE,
                "Float.MIN_VALUE == 2^(Emin-(N-1)) == 2^-149");
        check(Math.scalb(1.0, -1074) == Double.MIN_VALUE,
                "Double.MIN_VALUE == 2^(Emin-(N-1)) == 2^-1074");
        check(Math.scalb(1.0f, -150) == 0.0f && Math.scalb(1.0, -1075) == 0.0,
                "values below MIN_VALUE underflow to zero");
        check(Math.ulp(1.0f) == Math.scalb(1.0f, -23), "float N=24: ulp(1.0f) = 2^-23");
        check(Math.ulp(1.0) == Math.scalb(1.0, -52), "double N=53: ulp(1.0) = 2^-52");

        // (c) Ordering: -Inf < -MAX < -MIN < +-0 < MIN < MAX < +Inf.
        double[] ordered = {
            Double.NEGATIVE_INFINITY, -Double.MAX_VALUE, -Double.MIN_VALUE,
            -0.0, 0.0, Double.MIN_VALUE, Double.MAX_VALUE, Double.POSITIVE_INFINITY
        };
        for (int i = 0; i < ordered.length - 1; i++) {
            if (i == 3) {
                check(ordered[3] == ordered[4], "-0.0 == +0.0");
                check(Double.doubleToRawLongBits(ordered[3]) != Double.doubleToRawLongBits(ordered[4]),
                        "-0.0 and +0.0 have distinct bit patterns");
            } else {
                check(ordered[i] < ordered[i + 1],
                        "double ordering at index " + i + ": " + ordered[i] + " < " + ordered[i + 1]);
            }
        }
        float[] fordered = {
            Float.NEGATIVE_INFINITY, -Float.MAX_VALUE, -Float.MIN_VALUE,
            -0.0f, 0.0f, Float.MIN_VALUE, Float.MAX_VALUE, Float.POSITIVE_INFINITY
        };
        for (int i = 0; i < fordered.length - 1; i++) {
            if (i == 3) {
                check(fordered[3] == fordered[4], "float -0.0 == +0.0");
            } else {
                check(fordered[i] < fordered[i + 1],
                        "float ordering at index " + i);
            }
        }

        // NaN from invalid operations is unordered.
        double dnan = ddiv(0.0, 0.0);
        check(Double.isNaN(dnan), "0.0/0.0 produces NaN");
        check(Double.isNaN(dsub(Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY)),
                "Inf - Inf produces NaN");
        check(Double.isNaN(dmul(0.0, Double.POSITIVE_INFINITY)),
                "0.0 * Inf produces NaN");
        check(!(dnan == dnan) && !(dnan < 0.0) && !(dnan > 0.0) && dnan != dnan,
                "NaN is unordered and unequal to itself");

        float fnan = fdiv(0.0f, 0.0f);
        check(Float.isNaN(fnan), "0.0f/0.0f produces NaN");
        check(Float.isNaN(fsub(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)),
                "float Inf - Inf produces NaN");
        check(Float.isNaN(fmul(0.0f, Float.POSITIVE_INFINITY)),
                "float 0.0f * Inf produces NaN");
        check(!(fnan == fnan) && !(fnan < 0.0f) && !(fnan > 0.0f) && fnan != fnan,
                "float NaN is unordered and unequal to itself");
        check(Float.isNaN(fadd(fnan, 1.0f)), "NaN + 1.0f is NaN");

        // Creating and inspecting NaN bit patterns.
        check(Float.floatToRawIntBits(Float.NaN) == 0x7fc00000,
                "Float.NaN raw bits 0x7fc00000");
        check(Double.doubleToRawLongBits(Double.NaN) == 0x7ff8000000000000L,
                "Double.NaN raw bits 0x7ff8000000000000");
        float customF = Float.intBitsToFloat(0x7fc00001);
        check(Float.isNaN(customF) && Float.floatToRawIntBits(customF) == 0x7fc00001,
                "intBitsToFloat creates NaN with bit pattern 0x7fc00001");
        double customD = Double.longBitsToDouble(0x7ff8000000000001L);
        check(Double.isNaN(customD)
                && Double.doubleToRawLongBits(customD) == 0x7ff8000000000001L,
                "longBitsToDouble creates NaN with bit pattern 0x7ff8000000000001");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
