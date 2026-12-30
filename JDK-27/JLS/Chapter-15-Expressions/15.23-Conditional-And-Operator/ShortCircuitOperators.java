/*
 * @test
 * @summary JLS 15.23 / 15.24: the conditional-and && and conditional-or ||
 *          operators short-circuit, evaluating the right operand only when
 *          necessary.
 * @run main ShortCircuitOperators
 */

public class ShortCircuitOperators {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    // Records which right operands were evaluated, so short-circuiting is
    // observed at run time rather than constant-folded away.
    static int effects = 0;
    static boolean side(boolean value, int tag) { effects |= tag; return value; }

    public static void main(String[] args) {
        effects = 0;
        boolean r = false && side(true, 1);
        check(!r && effects == 0, "&& does not evaluate right operand when left is false");

        effects = 0;
        boolean r2 = true && side(false, 2);
        check(!r2 && effects == 2, "&& evaluates right operand when left is true");

        effects = 0;
        boolean s = true || side(false, 4);
        check(s && effects == 0, "|| does not evaluate right operand when left is true");

        effects = 0;
        boolean s2 = false || side(true, 8);
        check(s2 && effects == 8, "|| evaluates right operand when left is false");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
