/*
 * @test
 * @summary JLS 16.1.9 (Java SE 8): V is definitely assigned after ++a, --a,
 *          a++, or a-- iff a is V or V is definitely assigned after the
 *          operand expression; an increment or decrement of an already
 *          assigned variable leaves it definitely assigned.
 * @run main IncrementDecrementDA
 */

public class IncrementDecrementDA {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        int x = 0;
        x++;
        int y = x;
        check(y == 1 && x == 1, "postfix ++ leaves x definitely assigned");

        int z = 5;
        --z;
        int w = z;
        check(w == 4 && z == 4, "prefix -- leaves z definitely assigned");

        int u = 10;
        int v = ++u;
        int t = u++;
        check(v == 11 && t == 11 && u == 12, "prefix/postfix ++ update and leave u assigned");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
