/*
 * @test
 * @summary JLS 10.6 (Java SE 8): a trailing comma may appear after the last
 *          expression in an array initializer and is ignored.
 * @run main ArrayInitializerTrailingComma
 */

public class ArrayInitializerTrailingComma {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        int[] a = { 1, 2, };
        check(a.length == 2, "int[] trailing comma ignored");
        check(a[0] == 1 && a[1] == 2, "int[] values");

        String[] s = { "x", };
        check(s.length == 1 && "x".equals(s[0]), "String[] trailing comma ignored");

        int[][] m = { { 1, }, { 2, 3, }, };
        check(m.length == 2 && m[0].length == 1 && m[1].length == 2,
              "nested initializer trailing commas ignored");
        check(m[0][0] == 1 && m[1][1] == 3, "nested initializer values");

        int[] empty = {};
        check(empty.length == 0, "empty initializer has length zero");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
