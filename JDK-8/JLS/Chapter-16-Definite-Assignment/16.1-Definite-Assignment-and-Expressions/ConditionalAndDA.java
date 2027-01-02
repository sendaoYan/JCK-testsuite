/*
 * @test
 * @summary JLS 16.1.2 (Java SE 8): V is definitely assigned after a && b when
 *          true iff V is definitely assigned after b when true, so a variable
 *          assigned in the right operand is definitely assigned in the
 *          then-branch of an if whose condition is a && b (Example 16-1,
 *          first program).
 * @run main ConditionalAndDA
 */

public class ConditionalAndDA {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int run(int v) {
        int k;
        if (v > 0 && (k = 2) >= 0) {
            return k;   // a && b is true only if b was evaluated
        }
        return -1;
    }

    public static void main(String[] args) {
        check(run(1) == 2, "right operand assigned k before then-branch reads it");
        check(run(-1) == -1, "false left operand short-circuits the && expression");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
