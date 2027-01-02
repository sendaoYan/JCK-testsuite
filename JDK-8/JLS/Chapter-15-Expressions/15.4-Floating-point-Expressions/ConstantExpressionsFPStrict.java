/*
 * @test
 * @summary JLS 15.4 (Java SE 8): every constant expression is FP-strict;
 *          a non-constant expression is FP-strict only within a strictfp
 *          declaration.  Modern targets (x86-64, AArch64) use the double
 *          value set even for non-FP-strict expressions, so the extended
 *          exponent leeway is not observable here; this test asserts the
 *          IEEE result in both strictfp and non-strictfp contexts and notes
 *          the platform limitation.
 * @run main ConstantExpressionsFPStrict
 */

public class ConstantExpressionsFPStrict {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static double id(double d) { return d; }

    static final double CONST_OVERFLOW = 4.0 * 8e307 * 0.5;   // constant: always FP-strict

    strictfp static class Strict {
        static double mul(double d) { return 4.0 * d * 0.5; }
        static double dbl(double d) { return 2.0 * d; }
    }

    static class NonStrict {
        static double mul(double d) { return 4.0 * d * 0.5; }
        static double dbl(double d) { return 2.0 * d; }
    }

    public static void main(String[] args) {
        double d = id(8e307);

        check(Strict.mul(d) == Double.POSITIVE_INFINITY, "strictfp 4.0*d*0.5 overflows to Infinity");
        check(Strict.dbl(d) == 1.6E308, "strictfp 2.0*d is 1.6E308");

        // Non-FP-strict: spec permits extended exponent, but x86-64/AArch64
        // implement double value set, so the same IEEE result is expected.
        check(NonStrict.mul(d) == Double.POSITIVE_INFINITY, "non-strictfp 4.0*d*0.5 on modern target");
        check(NonStrict.dbl(d) == 1.6E308, "non-strictfp 2.0*d on modern target");

        check(CONST_OVERFLOW == Double.POSITIVE_INFINITY, "constant expression is always FP-strict");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
