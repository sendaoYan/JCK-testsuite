/*
 * @test
 * @summary JLS 16.2.10 (Java SE 8): after while (true) S a variable V is
 *          definitely assigned iff it is definitely assigned before every
 *          break whose break target is the while statement, because the
 *          condition true never has the value false (Example 16-1, second
 *          program).
 * @run main WhileTrueBreakDA
 */

public class WhileTrueBreakDA {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int run(int n) {
        int k;
        while (true) {
            k = n;
            if (k >= 5) break;
            n = 6;
        }
        return k;
    }

    public static void main(String[] args) {
        check(run(7) == 7, "first iteration breaks with k assigned");
        check(run(1) == 6, "second iteration assigns k = 6 before break");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
