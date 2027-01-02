/*
 * @test
 * @summary JLS 15.4/15.15.4/15.17.3 (Java SE 27): in Java SE 17 and later the
 *          Java SE Platform always requires strict evaluation of floating-point
 *          expressions, so the obsolete strictfp modifier has no effect on the
 *          evaluation of floating-point expressions; strictfp remains an
 *          accepted keyword (JLS 8.4.3.5, 9.4). Unary minus is not 0.0 - x
 *          (+0.0 case), % is not IEEE remainder, evaluation does not
 *          flush-to-zero (MIN_NORMAL * 0.5 != 0), rounding is ties-to-even, and
 *          NaN propagates through / and %.
 * @run main StrictfpTest
 */

public class StrictfpTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    strictfp double strictAdd(double a, double b) { return a + b; }
    double plainAdd(double a, double b) { return a + b; }

    // With an extended-exponent value set these intermediates would differ
    // from the double value set (overflow / gradual underflow), so comparing
    // the strictfp and non-strictfp results pins the "no effect" rule.
    strictfp double strictChain(double a, double b) { return a * b / b; }
    double plainChain(double a, double b) { return a * b / b; }

    strictfp double strictMul(double a, double b) { return a * b; }
    double plainMul(double a, double b) { return a * b; }

    static double sub(double a, double b) { return a - b; }
    static double neg(double a) { return -a; }
    static double rem(double a, double b) { return a % b; }
    static double div(double a, double b) { return a / b; }
    static double mul(double a, double b) { return a * b; }
    static double add(double a, double b) { return a + b; }

    strictfp class StrictfpClass {
        double twice(double x) { return x + x; }
    }

    static long bits(double d) { return Double.doubleToRawLongBits(d); }

    public static void main(String[] args) {
        StrictfpTest t = new StrictfpTest();

        // The same expression in strictfp and non-strictfp methods yields
        // bit-for-bit identical results.
        check(bits(t.strictAdd(0.1, 0.2)) == bits(t.plainAdd(0.1, 0.2)),
              "strictfp and plain addition agree bit-for-bit");
        check(bits(t.strictChain(1e308, 10.0)) == bits(t.plainChain(1e308, 10.0)),
              "overflow result agrees bit-for-bit (double value set)");
        check(bits(t.strictChain(1e-305, 1e5)) == bits(t.plainChain(1e-305, 1e5)),
              "underflow result agrees bit-for-bit (double value set)");
        check(Double.isInfinite(t.plainChain(1e308, 10.0)),
              "1e308 * 10 overflows the double value set to infinity");
        check(Double.isInfinite(t.strictMul(1e308, 10.0))
                && Double.isInfinite(t.plainMul(1e308, 10.0)),
              "strictfp and plain 1e308 * 10 both give Infinity");

        // -x is not equivalent to 0.0 - x: for x = +0.0 they have opposite signs
        check(bits(sub(0.0, 0.0)) != bits(neg(0.0)),
              "0.0 - 0.0 is +0.0 while -(0.0) is -0.0");
        check(bits(sub(0.0, 0.0)) == bits(0.0)
                && bits(neg(0.0)) == bits(-0.0),
              "sign bits of 0.0 - 0.0 and -(0.0)");

        // % is not IEEE remainder
        check(rem(5.0, 3.0) == 2.0 && Math.IEEEremainder(5.0, 3.0) == -1.0,
              "5.0 % 3.0 == 2.0 but Math.IEEEremainder(5, 3) == -1.0");

        // no flush-to-zero: subnormal result is preserved
        check(mul(Double.MIN_NORMAL, 0.5) != 0.0,
              "MIN_NORMAL * 0.5 is a non-zero subnormal (no flush-to-zero)");

        // ties-to-even rounding
        check((float) 33554433.0 == 33554432.0f,
              "float cast of 2^25+1 rounds to even 2^25");
        check((float) 33554435.0 == 33554436.0f,
              "float cast of 2^25+3 rounds to 2^25+4");
        check(add(9007199254740992.0, 1.0) == 9007199254740992.0,
              "double add of 2^53+1 rounds to even 2^53");
        check(add(9007199254740992.0, 3.0) == 9007199254740996.0,
              "double add of 2^53+3 rounds to even 2^53+4");

        // NaN propagates through / and %
        check(Double.isNaN(div(Double.NaN, 2.0)), "NaN / 2 is NaN");
        check(Double.isNaN(rem(Double.NaN, 2.0)), "NaN % 2 is NaN");

        // strictfp is still an accepted keyword on classes and methods.
        StrictfpClass sc = t.new StrictfpClass();
        check(bits(sc.twice(0.1)) == bits(0.1 + 0.1),
              "strictfp class member evaluates with the same strict semantics");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
