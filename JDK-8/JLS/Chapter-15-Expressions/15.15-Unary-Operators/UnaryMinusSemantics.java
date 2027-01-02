/*
 * @test
 * @summary JLS 15.15.4 (Java SE 8): unary minus on integer values wraps around
 *          for the minimum value without throwing, and -x == (~x) + 1 for all
 *          integer x; for floating point, negation inverts the sign: NaN stays
 *          NaN, infinities swap sign, and the zeros swap sign (-+0.0 is -0.0
 *          and --0.0 is +0.0).
 * @run main UnaryMinusSemantics
 */

public class UnaryMinusSemantics {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int negI(int x) { return -x; }
    static long negL(long x) { return -x; }
    static double negD(double x) { return -x; }
    static float negF(float x) { return -x; }
    static long bits(double v) { return Double.doubleToRawLongBits(v); }
    static int fbits(float v) { return Float.floatToRawIntBits(v); }

    public static void main(String[] args) {
        check(negI(Integer.MIN_VALUE) == Integer.MIN_VALUE,
              "-Integer.MIN_VALUE == Integer.MIN_VALUE (overflow, no exception)");
        check(negL(Long.MIN_VALUE) == Long.MIN_VALUE,
              "-Long.MIN_VALUE == Long.MIN_VALUE (overflow, no exception)");

        int[] ints = { 0, 1, -1, 7, 42, Integer.MIN_VALUE, Integer.MAX_VALUE };
        for (int x : ints) {
            check(negI(x) == (~x) + 1, "-x == (~x)+1 for int " + x);
        }
        long[] longs = { 0L, 1L, -1L, 7L, 42L, Long.MIN_VALUE, Long.MAX_VALUE };
        for (long x : longs) {
            check(negL(x) == (~x) + 1, "-x == (~x)+1 for long " + x);
        }

        check(Double.isNaN(negD(Double.NaN)), "unary minus of NaN is NaN");
        check(negD(Double.POSITIVE_INFINITY) == Double.NEGATIVE_INFINITY,
              "-(+Inf) == -Inf");
        check(negD(Double.NEGATIVE_INFINITY) == Double.POSITIVE_INFINITY,
              "-(-Inf) == +Inf");
        check(bits(negD(0.0)) == bits(-0.0), "-(+0.0) == -0.0");
        check(bits(negD(-0.0)) == 0L, "-(-0.0) == +0.0");
        check(negD(5.0) == -5.0, "-5.0");

        check(Float.isNaN(negF(Float.NaN)), "float -NaN is NaN");
        check(negF(Float.POSITIVE_INFINITY) == Float.NEGATIVE_INFINITY,
              "float -(+Inf) == -Inf");
        check(fbits(negF(0.0f)) == fbits(-0.0f), "float -(0.0f) == -0.0f");
        check(fbits(negF(-0.0f)) == 0, "float -(-0.0f) == +0.0f");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
