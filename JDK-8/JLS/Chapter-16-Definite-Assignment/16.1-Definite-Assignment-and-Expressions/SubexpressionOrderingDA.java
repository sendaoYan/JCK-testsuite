/*
 * @test
 * @summary JLS 16.1.10 (Java SE 8): immediate subexpressions are processed
 *          left to right -- the right operand of a binary operator, a
 *          non-first argument, an array index expression and a non-first
 *          array dimension expression are [un]assigned before them iff
 *          [un]assigned after the subexpression to their left.
 * @run main SubexpressionOrderingDA
 */

public class SubexpressionOrderingDA {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int f(int a, int b) { return a + b; }

    public static void main(String[] args) {
        int x;
        int y = (x = 1) + x;
        check(y == 2 && x == 1, "binary right operand sees left operand assignment");

        check(f((x = 2), x) == 4, "second argument sees first argument assignment");

        int[] a = new int[3];
        a[(x = 1)] = x;
        check(a[1] == 1, "assignment value sees array index assignment");

        int[][] b = new int[(x = 2)][x];
        check(b.length == 2 && b[0].length == 2, "second dimension sees first dimension assignment");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
