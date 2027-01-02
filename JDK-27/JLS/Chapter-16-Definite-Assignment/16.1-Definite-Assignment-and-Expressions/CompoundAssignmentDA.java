/*
 * @test
 * @summary JLS 16.1.8: a variable V is definitely assigned after an assignment
 *          expression a = b (or a op= b) iff a is V or V is definitely assigned
 *          after b, and V is definitely assigned before b iff V is definitely
 *          assigned after a. Thus a variable assigned by the left operand of an
 *          assignment expression is definitely assigned for the right operand
 *          and after the expression; the old value of a compound assignment's
 *          left-hand variable is read, so it must be assigned before.
 * @run main CompoundAssignmentDA
 */

public class CompoundAssignmentDA {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static boolean pick(boolean b) { return b; }

    public static void main(String[] args) {
        // JLS 16.1.8: V is definitely assigned before b iff V is definitely
        // assigned after a. x is unassigned before the assignment expression,
        // yet is definitely assigned after the left operand (x = 1), so it may
        // be read in the right operand and after the expression.
        int x;
        int y = (x = 1) + x;
        check(y == 2, "(x = 1) + x reads x after the assignment");

        int p;
        int q = (p = 4) + p + p;
        check(q == 12, "x definitely assigned after left operand for all uses");

        // JLS 16.1.8: V is definitely assigned after a op= b. A variable that
        // is definitely assigned before the if statement remains definitely
        // assigned after it when one branch assigns via a compound assignment.
        int n = 0;
        if (pick(true)) {
            n += 1;
        } else {
            n = 2;
        }
        check(n == 1, "n definitely assigned after compound assignment branch");

        // Compound assignment evaluation semantics (JLS 15.26.2).
        int a = 3;
        a &= 1;          // 3 & 1 == 1
        check(a == 1, "a &= 1");
        a |= 4;          // 1 | 4 == 5
        check(a == 5, "a |= 4");
        a ^= 5;          // 5 ^ 5 == 0
        check(a == 0, "a ^= 5");
        a += 2;          // 0 + 2 == 2
        check(a == 2, "a += 2");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
