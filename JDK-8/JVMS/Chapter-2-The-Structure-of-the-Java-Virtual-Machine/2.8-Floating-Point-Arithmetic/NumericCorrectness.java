/*
 * @test
 * @summary JVMS 2.8/2.11 (Java SE 8): floating-point arithmetic follows
 *          IEEE 754 without trapping (NaN, signed zeros, infinities,
 *          overflow/underflow, round-to-nearest-even, round-toward-zero
 *          conversions), and a hot computation agrees with its exact
 *          closed-form result under both the interpreter (-Xint) and full
 *          ahead-of-time compilation (-Xcomp), so interpreter/JIT divergence
 *          is caught as a wrong result.
 * @run main/othervm -Xint NumericCorrectness
 * @run main/othervm -Xcomp NumericCorrectness
 */

public class NumericCorrectness {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    // Route operands through method calls so the operations are performed at
    // run time instead of being constant-folded by javac.
    static double d(double x) { return x; }
    static float f(float x) { return x; }

    // FP-strict method (ACC_STRICT, JVMS 2.8.2).
    static strictfp double strictAdd(double a, double b) { return a + b; }

    public static void main(String[] args) {
        // Exact integer sums.
        long sum = 0;
        for (int i = 1; i <= 1_000_000; i++) sum += i;
        check(sum == 500000500000L, "sum 1..1e6 == n*(n+1)/2");

        long squares = 0;
        for (int i = 1; i <= 1000; i++) squares += (long) i * i;
        check(squares == 333833500L, "sum of squares 1..1000");

        // Sum of powers of two 2^0..2^52 == 2^53 - 1, exactly representable.
        double powers = 0.0;
        for (int i = 0; i <= 52; i++) powers += (double) (1L << i);
        check(powers == 9007199254740991.0, "sum 2^0..2^52 == 2^53 - 1");

        // Repeated doubling: 2^100 is an exact power of two.
        double dbl = 1.0;
        for (int i = 0; i < 100; i++) dbl *= 2.0;
        check(dbl == 0x1.0p100, "repeated doubling reaches 2^100 exactly");

        // JVMS 2.8.1: invalid operation, division by zero, overflow and
        // underflow do not throw or trap; they produce NaN / infinity / 0.
        double nan = d(0.0) / d(0.0);
        check(Double.isNaN(nan), "0.0/0.0 is NaN without trapping");
        check(Double.isNaN(d(Double.POSITIVE_INFINITY) - d(Double.POSITIVE_INFINITY)),
                "Inf - Inf is NaN");
        check(Double.isNaN(d(0.0) * d(Double.POSITIVE_INFINITY)), "0.0*Inf is NaN");
        check(d(1.0) / d(0.0) == Double.POSITIVE_INFINITY,
                "1.0/0.0 is +Infinity without trapping");
        check(d(-1.0) / d(0.0) == Double.NEGATIVE_INFINITY, "-1.0/0.0 is -Infinity");
        check(d(Double.MAX_VALUE) * d(2.0) == Double.POSITIVE_INFINITY,
                "overflow yields +Infinity without trapping");
        check(d(-Double.MAX_VALUE) * d(2.0) == Double.NEGATIVE_INFINITY,
                "negative overflow yields -Infinity");
        check(d(Double.MIN_VALUE) / d(2.0) == 0.0,
                "underflow of the smallest subnormal yields zero");
        check(d(1.0) / d(3.0) == 0x1.5555555555555p-2,
                "inexact quotient rounds to nearest double");

        float fnan = f(0.0f) / f(0.0f);
        check(Float.isNaN(fnan), "float 0.0f/0.0f is NaN without trapping");
        check(f(1.0f) / f(0.0f) == Float.POSITIVE_INFINITY, "float 1.0f/0.0f is +Infinity");
        check(f(-Float.MAX_VALUE) * f(2.0f) == Float.NEGATIVE_INFINITY,
                "float overflow yields -Infinity");

        // JVMS 2.8.1: rounding is round-to-nearest with ties to even.
        double halfUlp = d(0x1.0p-53);                  // half ulp of 1.0
        check(d(1.0) + halfUlp == 1.0,
                "tie below an even significand rounds to even (1.0)");
        double onePlusUlp = d(0x1.0000000000001p0);     // 1.0 + 2^-52 (odd LSB)
        check(onePlusUlp + halfUlp == 0x1.0000000000002p0,
                "tie above an odd significand rounds up to even");

        // JVMS 2.8.1: conversions from floating-point to integral round toward zero.
        check((int) d(2.9) == 2 && (int) d(-2.9) == -2,
                "double-to-int conversion rounds toward zero");
        check((long) d(3.9) == 3L && (long) d(-3.9) == -3L,
                "double-to-long conversion rounds toward zero");
        check((int) f(1.9f) == 1 && (int) f(-1.9f) == -1,
                "float-to-int conversion rounds toward zero");

        // JVMS 2.3.2: signed zeros compare equal but are distinguishable by
        // division; NaN is unordered and unequal to itself.
        check(d(0.0) == d(-0.0), "+0.0 compares equal to -0.0");
        check(d(1.0) / d(0.0) == Double.POSITIVE_INFINITY
                && d(1.0) / d(-0.0) == Double.NEGATIVE_INFINITY,
                "division distinguishes +0.0 from -0.0");
        check(Double.doubleToRawLongBits(d(0.0)) != Double.doubleToRawLongBits(d(-0.0)),
                "+0.0 and -0.0 have distinct bit patterns");
        check(nan != nan && !(nan < 1.0) && !(nan > 1.0) && !(nan == 1.0),
                "NaN is unordered and unequal to itself");

        // JVMS 2.8.2: FP-strict (ACC_STRICT) and non-FP-strict methods agree
        // on the standard double value set.
        check(strictAdd(0x1.0p53, 1.0) == d(0x1.0p53) + d(1.0),
                "strictfp and default FP modes agree on a tie-to-even sum");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
