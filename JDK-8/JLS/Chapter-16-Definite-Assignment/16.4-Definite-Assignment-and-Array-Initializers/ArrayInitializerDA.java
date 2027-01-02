/*
 * @test
 * @summary JLS 16.4 (Java SE 8): after a non-empty array initializer V is
 *          [un]assigned iff it is [un]assigned after the last variable
 *          initializer; before each initializer other than the first V has
 *          the state after the initializer to its left.  An empty array
 *          initializer preserves the state before it.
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
        check(a.length == 3 && a[0] == 1 && a[1] == 2 && a[2] == 2,
                "array initializer elements evaluated left to right");

        int before = 7;
        int[] empty = { };
        check(empty.length == 0 && before == 7, "empty array initializer leaves state unchanged");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
