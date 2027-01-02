/*
 * @test
 * @summary JLS 8.3 / 10.2: bracket pairs in a field declarator contribute to
 *          the declared array type; "int[] a[], b;" declares a as int[][] and
 *          b as int[].
 * @run main ArrayDeclaratorBracketTypes
 */
import java.lang.reflect.Field;

public class ArrayDeclaratorBracketTypes {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    int[] a[], b;

    public static void main(String[] args) throws Exception {
        Field fa = ArrayDeclaratorBracketTypes.class.getDeclaredField("a");
        Field fb = ArrayDeclaratorBracketTypes.class.getDeclaredField("b");
        check(fa.getType() == int[][].class, "a is int[][]: " + fa.getType());
        check(fb.getType() == int[].class, "b is int[]: " + fb.getType());
        ArrayDeclaratorBracketTypes t = new ArrayDeclaratorBracketTypes();
        t.a = new int[1][2];
        t.b = new int[3];
        check(t.a.length == 1 && t.a[0].length == 2, "a usable as int[][]");
        check(t.b.length == 3, "b usable as int[]");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
