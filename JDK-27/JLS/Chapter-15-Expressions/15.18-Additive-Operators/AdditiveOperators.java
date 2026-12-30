/*
 * @test
 * @summary JLS 15.18: additive operators; string concatenation converts
 *          non-String operands left-to-right, with null becoming "null".
 * @run main AdditiveOperators
 */

public class AdditiveOperators {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    // Route operands through method calls so the operations below are evaluated
    // at run time instead of being constant-folded by javac.
    static int v(int x) { return x; }
    static double vd(double d) { return d; }
    static Object nil() { return null; }

    public static void main(String[] args) {
        check(v(1) + v(2) == 3, "+");
        check(v(5) - v(3) == 2, "-");

        String a = "a", b = "b";
        check("ab".equals(a + b), "string concat");
        check("x12".equals("x" + v(1) + v(2)), "left-to-right concat");
        check("3x".equals(v(1) + v(2) + "x"), "numeric then concat");
        check("v=null".equals("v=" + nil()), "null concat");
        check("1.5".equals("" + vd(1.5)), "double concat");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
