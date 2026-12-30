/*
 * @test
 * @summary JLS 15.17: multiplication, division and remainder. Integer division
 *          truncates toward zero, remainder takes the sign of the dividend, and
 *          integer division/remainder by zero throws ArithmeticException.
 * @run main MultiplicativeOperators
 */

public class MultiplicativeOperators {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    // Route operands through method calls so the operations are evaluated at
    // run time instead of being constant-folded by javac.
    static int v(int x) { return x; }
    static double vd(double d) { return d; }

    public static void main(String[] args) {
        check(v(6) * v(7) == 42, "*");
        check(v(7) / v(2) == 3, "7 / 2");
        check(v(-7) / v(2) == -3, "-7 / 2 (truncate toward zero)");
        check(v(7) % v(2) == 1, "7 % 2");
        check(v(-7) % v(2) == -1, "-7 % 2 (sign of dividend)");
        check(v(7) % v(-2) == 1, "7 % -2 (sign of dividend)");

        try {
            int x = v(1) / v(0);
            throw new AssertionError("1/0 did not throw");
        } catch (ArithmeticException e) {
            check(true, "int division by zero throws");
        }

        check(vd(7.0) / v(2) == 3.5, "floating-point division");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
