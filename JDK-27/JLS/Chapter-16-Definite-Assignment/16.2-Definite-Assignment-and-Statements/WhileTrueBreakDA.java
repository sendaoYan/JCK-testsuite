/*
 * @test
 * @summary JLS 16.2.10: the condition of while (true) is a constant expression
 *          whose value is true, so "assigned after e when false" holds
 *          vacuously; a variable assigned before every break that exits the
 *          loop is definitely assigned after the loop (Example 16-1).
 * @run main WhileTrueBreakDA
 */

public class WhileTrueBreakDA {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        int k;
        int n = 3;
        while (true) {
            k = n;
            if (k >= 5) break;
            n = 6;
        }
        check(k == 6, "k is definitely assigned after while (true) with break: k=" + k);

        int j;
        while (true) {
            j = 42;
            break;
        }
        check(j == 42, "simple while (true) with break");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
