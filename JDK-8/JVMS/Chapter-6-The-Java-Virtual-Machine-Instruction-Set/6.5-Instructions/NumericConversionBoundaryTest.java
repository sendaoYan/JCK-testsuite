/*
 * @test
 * @summary JVMS 6.5: conversion boundary rules.  f2i/d2i/f2l/d2l map NaN to
 *          zero and saturate infinities and out-of-range values to MIN/MAX;
 *          d2f overflows to infinity and underflows to signed zero; i2f/l2f
 *          round to nearest; f2d is exact.  Operands are passed through
 *          helper methods so javac emits the conversion opcodes at run time.
 * @run main NumericConversionBoundaryTest
 */

public class NumericConversionBoundaryTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int f2i(float v) { return (int) v; }
    static long f2l(float v) { return (long) v; }
    static int d2i(double v) { return (int) v; }
    static long d2l(double v) { return (long) v; }
    static float d2f(double v) { return (float) v; }
    static float i2f(int v) { return (float) v; }
    static float l2f(long v) { return (float) v; }
    static double l2d(long v) { return (double) v; }
    static double f2d(float v) { return (double) v; }

    public static void main(String[] args) {
        // f2i / d2i saturation and NaN -> 0 (including negative NaN)
        check(f2i(Float.POSITIVE_INFINITY) == Integer.MAX_VALUE, "f2i +inf -> MAX");
        check(f2i(Float.NEGATIVE_INFINITY) == Integer.MIN_VALUE, "f2i -inf -> MIN");
        check(f2i(Float.NaN) == 0, "f2i NaN -> 0");
        check(f2i(Float.intBitsToFloat(0xFFC00000)) == 0, "f2i negative NaN -> 0");
        check(d2i(Double.POSITIVE_INFINITY) == Integer.MAX_VALUE, "d2i +inf -> MAX");
        check(d2i(Double.NEGATIVE_INFINITY) == Integer.MIN_VALUE, "d2i -inf -> MIN");
        check(d2i(Double.longBitsToDouble(0xFFF8000000000000L)) == 0, "d2i negative NaN -> 0");
        check(f2i(2147483648.0f) == Integer.MAX_VALUE, "f2i 2^31 saturates to MAX");
        check(d2i(-2147483649.0) == Integer.MIN_VALUE, "d2i below MIN saturates to MIN");

        // f2l / d2l NaN and infinity saturation
        check(f2l(Float.NaN) == 0L, "f2l NaN -> 0");
        check(f2l(Float.POSITIVE_INFINITY) == Long.MAX_VALUE, "f2l +inf -> MAX");
        check(f2l(Float.NEGATIVE_INFINITY) == Long.MIN_VALUE, "f2l -inf -> MIN");
        check(d2l(Double.NaN) == 0L, "d2l NaN -> 0");
        check(d2l(Double.POSITIVE_INFINITY) == Long.MAX_VALUE, "d2l +inf -> MAX");
        check(d2l(Double.NEGATIVE_INFINITY) == Long.MIN_VALUE, "d2l -inf -> MIN");
        check(d2l(9223372036854775808.0) == Long.MAX_VALUE, "d2l 2^63 saturates to MAX");
        check(f2l(-9223372036854775808.0f) == Long.MIN_VALUE, "f2l -2^63 saturates to MIN");

        // d2f overflow -> infinity, tiny -> signed zero, exact small values
        check(d2f(Double.MAX_VALUE) == Float.POSITIVE_INFINITY, "d2f MAX_VALUE -> +inf");
        check(d2f(-Double.MAX_VALUE) == Float.NEGATIVE_INFINITY, "d2f -MAX_VALUE -> -inf");
        check(Float.floatToRawIntBits(d2f(1e-300)) == Float.floatToRawIntBits(0.0f),
              "d2f 1e-300 -> +0.0f");
        check(Float.floatToRawIntBits(d2f(-1e-300)) == Float.floatToRawIntBits(-0.0f),
              "d2f -1e-300 -> -0.0f");
        check(d2f(-1.0) == -1.0f, "d2f -1.0 == -1.0f");
        check(d2f(Double.NaN) != d2f(Double.NaN), "d2f NaN stays NaN");

        // i2f / l2f round to nearest
        check(i2f(Integer.MAX_VALUE) == 2.14748365E9f,
              "i2f Integer.MAX_VALUE rounds to 2.14748365E9f");
        check(i2f(Integer.MAX_VALUE) == 2147483648.0f, "i2f MAX rounds up to 2^31f");
        check(i2f(16777217) == 16777216.0f, "i2f 2^24+1 rounds to even");
        check(l2f(Long.MAX_VALUE) == 9223372036854775808.0f, "l2f MAX rounds to 2^63f");
        check(l2f(-Long.MAX_VALUE) == -9223372036854775808.0f, "l2f -MAX rounds to -2^63f");

        // l2d rounds to nearest
        check(l2d(Long.MAX_VALUE) == 9.223372036854776E18,
              "l2d Long.MAX_VALUE == 9.223372036854776E18");
        check(l2d(9007199254740993L) == 9007199254740992.0,
              "l2d 2^53+1 rounds to even 2^53");

        // f2d is exact
        float third = 1.0f / 3.0f;
        check(f2d(third) == (double) third, "f2d(1.0f/3) equals exact double widening");
        check(Double.doubleToRawLongBits(f2d(third))
              == Double.doubleToRawLongBits((double) third),
              "f2d preserves the exact float value bits");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
