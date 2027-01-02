/*
 * @test
 * @summary JLS 16.4: array initializers propagate definite assignment from left
 *          to right like variable initializers; a variable assigned in one
 *          initializer is definitely assigned before the next one and after
 *          the array initializer.
 * @run main ArrayInitializerDA
 */

public class ArrayInitializerDA {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        int x;
        int[] a = { 1, (x = 2), x };
        check(x == 2, "x assigned in array initializer is definitely assigned after it");
        check(a.length == 3 && a[0] == 1 && a[1] == 2 && a[2] == 2, "array contents");

        int y;
        int[] b = { (y = 5) };
        check(y == 5 && b[0] == 5, "y assigned in single initializer");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
