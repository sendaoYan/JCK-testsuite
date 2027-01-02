/*
 * @test
 * @summary JLS 16.1.8 (Java SE 8): a compound assignment a op= b definitely
 *          assigns its left-hand variable; after an assignment expression whose
 *          left-hand side is V, V is definitely assigned.
 * @run main CompoundAssignmentDA
 */

public class CompoundAssignmentDA {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        int x = 3;
        x &= 1;
        check(x == 1, "x &= 1");
        x |= 4;
        check(x == 5, "x |= 4");
        x ^= 5;
        check(x == 0, "x ^= 5");
        x += 2;
        check(x == 2, "x += 2");

        // JLS 16.1.8: V is definitely assigned after an assignment expression
        // whose left-hand side is V (disjunct "a is V").
        int y;
        boolean ok = (y = 7) == 7;
        check(ok && y == 7, "simple assignment expression definitely assigns y");

        // The assignment in the left operand of + is seen by the right operand
        // (JLS 16.1.10 rightmost-immediate-subexpression rules).
        int k;
        int sum = (k = 1) + k;
        check(sum == 2 && k == 1, "assignment expression assigns k before later operand");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
