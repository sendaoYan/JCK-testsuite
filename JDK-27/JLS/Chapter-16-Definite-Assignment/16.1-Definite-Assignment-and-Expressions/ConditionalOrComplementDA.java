/*
 * @test
 * @summary JLS 16.1.3 / 16.1.4: a || b is definitely assigned when false iff b
 *          is definitely assigned when false, and !a is definitely assigned
 *          when true iff a is definitely assigned when false; a variable
 *          assigned in the right operand of || is therefore definitely
 *          assigned in the then-branch of "if (!(a || b))".
 * @run main ConditionalOrComplementDA
 */

public class ConditionalOrComplementDA {
    static int pick(boolean b) {
        int x;
        if (!(b || (x = 1) == 1)) {
            return x;   // x is definitely assigned here
        }
        return -1;
    }

    public static void main(String[] args) {
        if (pick(true) != -1) throw new AssertionError("pick(true)");
        if (pick(false) != -1) throw new AssertionError("pick(false)");
        System.out.println("PASS");
    }
}
