/*
 * @test
 * @summary JLS 15.7.3: evaluation respects parentheses and operator precedence.
 *          Multiplicative operators bind tighter than additive, both are
 *          left-associative, shift binds looser than additive but tighter than
 *          relational, and parentheses override the default precedence.
 *          Implementations may not algebraically rearrange floating-point
 *          expressions: 4.0*d*0.5 is Infinity for d = 8E307 while 2.0*d is
 *          1.6E308, and !(x < y) differs from x >= y when x is NaN.
 * @run main PrecedenceAndAssociativity
 */

public class PrecedenceAndAssociativity {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    // Route operands through a method call so the whole expression is evaluated
    // at run time instead of being constant-folded by javac.
    static int v(int x) { return x; }
    static double d(double x) { return x; }

    public static void main(String[] args) {
        // multiplicative binds tighter than additive
        check(v(2) + v(3) * v(4) == 14, "2 + 3*4 == 14, not 20");
        check(v(2) * v(3) + v(4) == 10, "2*3 + 4 == 10");
        check(v(10) - v(3) * v(2) == 4, "10 - 3*2 == 4");
        // additive left-associative
        check(v(10) - v(3) - v(2) == 5, "10-3-2 == 5, not 9");
        check(v(10) + v(3) - v(2) == 11, "10+3-2 == 11");
        // multiplicative left-associative
        check(v(20) / v(5) / v(2) == 2, "20/5/2 == 2, not 8");
        check(v(100) / v(10) * v(2) == 20, "100/10*2 == 20");
        // unary minus binds tighter than multiplicative
        check(-v(2) * v(3) == -6, "-2*3 == -6");
        check(v(2) * -v(3) == -6, "2*-3 == -6");
        // shift binds looser than additive
        check(v(1) + v(1) << v(2) == 8, "1+1<<2 == 8 (additive first)");
        check((v(1) + v(1)) << v(2) == 8, "(1+1)<<2 == 8");
        // shift binds tighter than relational
        check(v(1) << v(2) > 3, "1<<2 > 3 (shift first)");
        // parentheses override precedence
        check((v(2) + v(3)) * v(4) == 20, "(2+3)*4 == 20");
        check(v(10) - (v(3) - v(2)) == 9, "10-(3-2) == 9");
        check(v(20) / (v(5) / v(2)) == 10, "20/(5/2) == 10");

        // JLS 15.7.3: floating-point evaluation must not be rearranged.
        // (4.0*d)*0.5 overflows to Infinity; 2.0*d is 1.6E308.
        double big = d(8E307);
        double leftAssoc = 4.0 * big * 0.5;
        double twice = 2.0 * big;
        check(Double.isInfinite(leftAssoc) && twice == 1.6E308,
              "4.0*d*0.5 is Infinity while 2.0*d is 1.6E308");

        // !(x < y) and x >= y differ for NaN
        double nan = d(0.0) / d(0.0);
        check(!(nan < nan), "!(NaN < NaN) is true");
        check(!(nan >= nan), "NaN >= NaN is false");
        check(!(nan < nan) != (nan >= nan),
              "!(x < y) != (x >= y) when x is NaN");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
