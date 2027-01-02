/*
 * @test
 * @summary JLS 16.1.3 (Java SE 8): V is definitely assigned after a || b when
 *          true iff it is definitely assigned after a when true AND after b
 *          when true; V is definitely assigned before b iff it is definitely
 *          assigned after a when false.
 * @run main ConditionalOrDA
 */

public class ConditionalOrDA {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int run(int v) {
        int k;
        if ((k = v) > 0 || (k = 2) > 0) {
            return k;   // both operands assign k; a assigns k even when false
        }
        return -1;
    }

    public static void main(String[] args) {
        check(run(1) == 1, "left operand true short-circuits || and assigns k");
        check(run(-1) == 2, "false left operand assigns k, right operand assigns k again");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
