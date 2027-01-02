/*
 * @test
 * @summary JLS 11.3 (Java SE 8): exceptions are precise: all effects of the
 *          expressions and statements evaluated before the point from which the
 *          exception is thrown appear to have taken place, and no effects of
 *          expressions or statements after that point appear to have been
 *          evaluated.
 * @run main PreciseExceptions
 */

public class PreciseExceptions {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final StringBuilder log = new StringBuilder();
    static int counter;

    static int side(int n) {
        log.append(n);
        return n;
    }

    static int boom() {
        throw new RuntimeException("boom");
    }

    static int boom2() {
        throw new RuntimeException("boom2");
    }

    public static void main(String[] args) {
        // Statements before the throw point take effect; statements after it
        // are not executed.
        log.setLength(0);
        try {
            side(1);
            side(2);
            boom();
            side(3);
        } catch (RuntimeException expected) {
            // expected
        }
        check(log.toString().equals("12"), "effects before throw only: " + log);

        // Expression operands are evaluated left to right: operands before the
        // throwing operand take effect, and operands after it are not evaluated.
        log.setLength(0);
        try {
            int unused = side(1) + side(2) + boom() + side(3);
            check(unused == -1, "unreachable");
        } catch (RuntimeException expected) {
            // expected
        }
        check(log.toString().equals("12"), "operand after throwing term not evaluated: " + log);

        // boom() on the left of a binary expression: the side effect on the
        // right must not be evaluated.
        counter = 0;
        try {
            int r = boom() + counter++;
            check(r == -1, "unreachable");
        } catch (RuntimeException expected) {
            // expected
        }
        check(counter == 0, "post-increment right of throw not evaluated");

        // Array assignment: the array reference and index subexpressions are
        // evaluated before the right-hand operand. When the index throws, the
        // right-hand side effect does not occur and no store takes place.
        counter = 0;
        int[] a = new int[1];
        try {
            a[boom2()] = ++counter;
        } catch (RuntimeException expected) {
            // expected
        }
        check(counter == 0, "RHS of array assignment not evaluated when index throws");
        check(a[0] == 0, "array not modified when index throws");

        // When the right-hand operand throws, the index side effect has already
        // taken place (it is before the throw point) but no assignment occurs.
        int idx = 0;
        try {
            a[idx++] = boom();
        } catch (RuntimeException expected) {
            // expected
        }
        check(idx == 1, "index side effect before throw took place: " + idx);
        check(a[0] == 0, "array not modified when RHS throws");

        // Left operand before the throwing right operand: counter++ precedes
        // boom() in evaluation order, so it takes effect.
        counter = 0;
        try {
            int q = (counter++) + boom();
            check(q == -1, "unreachable");
        } catch (RuntimeException expected) {
            // expected
        }
        check(counter == 1, "left operand before throw took effect");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
