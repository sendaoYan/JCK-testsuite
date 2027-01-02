/*
 * @test
 * @summary JLS 16.1.1 / 16.1.5: for a boolean constant expression whose value
 *          is true, V is [un]assigned after it when false vacuously, so in
 *          "a ? b : c" the unselected arm c need not assign V; a non-literal
 *          constant expression such as (1 < 2) or !false has a compile-time
 *          constant value.
 * @run main ConstantExpressionConditionalDA
 */

public class ConstantExpressionConditionalDA {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        int x;
        int y = (1 < 2) ? (x = 1) : 0;
        int z = x;   // x is definitely assigned after ?: with constant true condition
        check(y == 1 && z == 1, "(1 < 2) is a constant expression with value true");

        int a;
        int c = (!false) ? (a = 2) : 0;
        int d = a;
        check(c == 2 && d == 2, "(!false) is a constant expression with value true");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
