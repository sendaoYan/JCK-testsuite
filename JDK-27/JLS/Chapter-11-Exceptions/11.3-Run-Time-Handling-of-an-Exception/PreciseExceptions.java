/*
 * @test
 * @summary JLS 11.3: exceptions are precise: effects of statements and expressions
 *          evaluated before the throw point appear to have taken place, and none
 *          after it appear to have been evaluated.
 * @run main PreciseExceptions
 */

public class PreciseExceptions {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final StringBuilder log = new StringBuilder();

    static int side(int n) {
        log.append(n);
        return n;
    }

    static int boom() {
        throw new RuntimeException("boom");
    }

    public static void main(String[] args) {
        // Statements evaluated before the throw point take effect.
        try {
            side(1);
            side(2);
            boom();
        } catch (RuntimeException expected) {
            // expected
        }
        check(log.toString().equals("12"), "effects before throw: " + log);

        // Expression operands are evaluated left to right; those evaluated
        // before boom() take effect, and nothing after it is evaluated.
        log.setLength(0);
        try {
            int unused = side(1) + side(2) + boom();
            check(unused == -1, "unreachable");
        } catch (RuntimeException expected) {
            // expected
        }
        check(log.toString().equals("12"), "operands before throw: " + log);

        // Array assignment: the array reference and index subexpressions are
        // evaluated before the right-hand operand. When the right-hand operand
        // throws, the index side effect has taken place but no assignment occurs.
        int[] arr = new int[1];
        int idx = 0;
        try {
            arr[idx++] = boom();
        } catch (RuntimeException expected) {
            // expected
        }
        check(idx == 1, "index side effect before throw took place: " + idx);
        check(arr[0] == 0, "assignment did not take place");

        // When the index subexpression throws, the right-hand operand is not
        // evaluated at all.
        log.setLength(0);
        int[] arr2 = new int[1];
        try {
            arr2[boom()] = side(3);
        } catch (RuntimeException expected) {
            // expected
        }
        check(log.length() == 0, "right-hand operand not evaluated: " + log);
        check(arr2[0] == 0, "no assignment when index throws");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
