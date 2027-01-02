/*
 * @test
 * @summary JLS 15.7.3 (Java SE 8): an implementation may not rewrite an
 *          expression using algebraic identities such as !(x<y) -> x>=y
 *          (different for NaN) or 4.0*d*0.5 -> 2.0*d (different on overflow),
 *          even for infinity and NaN.
 * @run main AlgebraicRewriteNotApplied
 */

strictfp public class AlgebraicRewriteNotApplied {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    // Keep d non-constant so the expression is evaluated at run time.
    static double id(double d) { return d; }

    public static void main(String[] args) {
        double d = id(8e307);
        check(Double.isInfinite(4.0 * d * 0.5), "4.0*d*0.5 overflows to Infinity");
        check(2.0 * d == 1.6E308, "2.0*d is finite 1.6E308");

        double x = id(Double.NaN);
        check(!(x < 1.0), "!(NaN < 1.0) is true");
        check(!(x >= 1.0), "!(NaN >= 1.0) is true; !(x<y) is not x>=y");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
