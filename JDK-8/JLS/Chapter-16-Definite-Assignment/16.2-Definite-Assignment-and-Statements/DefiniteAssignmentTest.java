/*
 * @test
 * @summary JLS 16.2.7 (Java SE 8): a local variable is definitely assigned after
 *          an if-else statement when both branches assign it (Example 16-2);
 *          a blank final local may be assigned once on every path (Example
 *          16-3, with 16.1.8).
 * @run main DefiniteAssignmentTest
 */

public class DefiniteAssignmentTest {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        int x;
        boolean b = true;
        if (b) x = 1; else x = 2;
        check(x == 1, "x definitely assigned on both branches");

        final int y;
        y = 5;
        check(y == 5, "blank final assigned once");

        // JLS 16.2.7 Example 16-2: both arms of if-else assign k.
        int k;
        if (b) k = 3; else k = 4;
        check(k == 3, "Example 16-2 if-else assigns k on both branches");

        // JLS 16.2.7 Example 16-3: blank final assigned exactly once per branch.
        final int z;
        if (b) {
            z = 3;
            check(z == 3, "Example 16-3 then-branch assignment");
        } else {
            z = 4;
            check(z == 4, "Example 16-3 else-branch assignment");
        }
        check(z == 3, "Example 16-3 z assigned exactly once");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
