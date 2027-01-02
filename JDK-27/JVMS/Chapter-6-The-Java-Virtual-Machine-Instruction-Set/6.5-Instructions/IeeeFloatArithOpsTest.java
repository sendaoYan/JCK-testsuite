/*
 * @test
 * @summary JVMS 6.5: IEEE 754 arithmetic special cases for fadd/dadd, fsub/
 *          dsub, fmul/dmul, fdiv/ddiv, fneg/dneg and d2f: NaN propagation,
 *          infinity combinations, signed-zero results checked via raw bits,
 *          overflow to infinity, gradual underflow to signed zero, and no
 *          runtime exceptions.
 * @compile IeeeFloatArithOps.jasm
 * @run main IeeeFloatArithOpsTest
 */

public class IeeeFloatArithOpsTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static long dbits(double v) { return Double.doubleToRawLongBits(v); }
    static int fbits(float v) { return Float.floatToRawIntBits(v); }

    public static void main(String[] args) {
        final float fnan = Float.NaN, finf = Float.POSITIVE_INFINITY, fninf = Float.NEGATIVE_INFINITY;
        final float fpz = 0.0f, fnz = -0.0f;
        final double dnan = Double.NaN, dinf = Double.POSITIVE_INFINITY, dninf = Double.NEGATIVE_INFINITY;
        final double dpz = 0.0, dnz = -0.0;

        // fadd / dadd
        check(Float.isNaN(IeeeFloatArithOps.fadd(fnan, 1.0f)), "fadd NaN propagates");
        check(Float.isNaN(IeeeFloatArithOps.fadd(1.0f, fnan)), "fadd NaN propagates (rhs)");
        check(Double.isNaN(IeeeFloatArithOps.dadd(dnan, 1.0)), "dadd NaN propagates");
        check(Float.isNaN(IeeeFloatArithOps.fadd(finf, fninf)), "fadd inf + -inf = NaN");
        check(Double.isNaN(IeeeFloatArithOps.dadd(dinf, dninf)), "dadd inf + -inf = NaN");
        check(IeeeFloatArithOps.fadd(finf, 3.0f) == finf, "fadd inf + finite = inf");
        check(IeeeFloatArithOps.dadd(dninf, -3.0) == dninf, "dadd -inf + finite = -inf");
        check(fbits(IeeeFloatArithOps.fadd(fpz, fnz)) == fbits(fpz), "fadd +0 + -0 = +0");
        check(dbits(IeeeFloatArithOps.dadd(dpz, dnz)) == dbits(dpz), "dadd +0 + -0 = +0");
        check(fbits(IeeeFloatArithOps.fadd(fnz, fnz)) == fbits(fnz), "fadd -0 + -0 = -0");
        check(dbits(IeeeFloatArithOps.dadd(dnz, dnz)) == dbits(dnz), "dadd -0 + -0 = -0");
        check(dbits(IeeeFloatArithOps.dadd(3.5, -3.5)) == dbits(dpz), "dadd x + -x = +0");

        // fsub / dsub
        check(fbits(IeeeFloatArithOps.fsub(fpz, fnz)) == fbits(fpz), "fsub +0 - -0 = +0");
        check(dbits(IeeeFloatArithOps.dsub(dpz, dnz)) == dbits(dpz), "dsub +0 - -0 = +0");
        check(dbits(IeeeFloatArithOps.dsub(dnz, dpz)) == dbits(dnz), "dsub -0 - +0 = -0");
        check(Double.isNaN(IeeeFloatArithOps.dsub(dinf, dinf)), "dsub inf - inf = NaN");
        check(Float.isNaN(IeeeFloatArithOps.fsub(fnan, 1.0f)), "fsub NaN propagates");
        check(dbits(IeeeFloatArithOps.dsub(3.5, 3.5)) == dbits(dpz), "dsub x - x = +0");

        // fmul / dmul
        check(Float.isNaN(IeeeFloatArithOps.fmul(finf, fpz)), "fmul inf * 0 = NaN");
        check(Double.isNaN(IeeeFloatArithOps.dmul(dinf, dnz)), "dmul inf * 0 = NaN");
        check(IeeeFloatArithOps.fmul(Float.MAX_VALUE, 2.0f) == finf, "fmul overflow -> +inf");
        check(IeeeFloatArithOps.dmul(Double.MAX_VALUE, 2.0) == dinf, "dmul overflow -> +inf");
        check(IeeeFloatArithOps.fmul(-Float.MAX_VALUE, 2.0f) == fninf, "fmul negative overflow -> -inf");
        check(dbits(IeeeFloatArithOps.dmul(Double.MIN_VALUE, 0.5)) == dbits(dpz),
              "dmul gradual underflow -> +0");
        check(dbits(IeeeFloatArithOps.dmul(-Double.MIN_VALUE, 0.5)) == dbits(dnz),
              "dmul negative underflow -> -0");
        check(IeeeFloatArithOps.dmul(Double.MIN_VALUE, 2.0) == Double.MIN_VALUE * 2.0,
              "dmul subnormal result is not flushed to zero");

        // fneg / dneg
        check(fbits(IeeeFloatArithOps.fneg(fpz)) == fbits(fnz), "fneg +0 = -0");
        check(fbits(IeeeFloatArithOps.fneg(fnz)) == fbits(fpz), "fneg -0 = +0");
        check(Float.isNaN(IeeeFloatArithOps.fneg(fnan)), "fneg NaN stays NaN");
        check(dbits(IeeeFloatArithOps.dneg(dpz)) == dbits(dnz), "dneg +0 = -0");
        check(dbits(IeeeFloatArithOps.dneg(dnz)) == dbits(dpz), "dneg -0 = +0");
        check(Double.isNaN(IeeeFloatArithOps.dneg(dnan)), "dneg NaN stays NaN");

        // d2f
        check(Float.isNaN(IeeeFloatArithOps.d2f(dnan)), "d2f NaN -> NaN");
        check(fbits(IeeeFloatArithOps.d2f(1e-300)) == fbits(fpz), "d2f tiny positive -> +0.0f");
        check(fbits(IeeeFloatArithOps.d2f(-1e-300)) == fbits(fnz), "d2f tiny negative -> -0.0f");
        check(IeeeFloatArithOps.d2f(Double.MAX_VALUE) == finf, "d2f overflow -> +inf");
        check(IeeeFloatArithOps.d2f(1.5) == 1.5f, "d2f 1.5 exact");

        // fdiv / ddiv
        check(Float.isNaN(IeeeFloatArithOps.fdiv(fpz, fpz)), "fdiv 0/0 = NaN");
        check(Double.isNaN(IeeeFloatArithOps.ddiv(dpz, dpz)), "ddiv 0/0 = NaN");
        check(Double.isNaN(IeeeFloatArithOps.ddiv(dinf, dinf)), "ddiv inf/inf = NaN");
        check(IeeeFloatArithOps.fdiv(1.0f, fnz) == fninf, "fdiv 1/-0 = -inf");
        check(dbits(IeeeFloatArithOps.ddiv(dpz, 5.0)) == dbits(dpz), "ddiv 0/5 = +0");
        check(IeeeFloatArithOps.fdiv(1.0f, fpz) == finf, "fdiv 1/+0 = +inf");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
