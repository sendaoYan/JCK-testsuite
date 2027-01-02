/*
 * @test
 * @summary JLS 15.4 (Java SE 27): in Java SE 17 and later the Java SE Platform
 *          always requires strict evaluation of floating-point expressions, so
 *          the obsolete strictfp modifier has no effect on the evaluation of
 *          floating-point expressions; strictfp remains an accepted keyword
 *          (JLS 8.4.3.5, 9.4).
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

        // strictfp is still an accepted keyword on classes and methods.
        StrictfpClass sc = t.new StrictfpClass();
        check(bits(sc.twice(0.1)) == bits(0.1 + 0.1),
              "strictfp class member evaluates with the same strict semantics");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
