/*
 * @test
 * @summary JLS 10.6 / 8.3: an array initializer may be specified in a field
 *          declaration (both static and instance fields) to create the array
 *          and provide its initial values.
 * @run main ArrayInitializerInFieldDeclaration
 */

public class ArrayInitializerInFieldDeclaration {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    static int[] f = { 1, 2 };
    String[] g = { "a", };
    int[][] h = { { 1 }, { 2, 3 } };

    public static void main(String[] args) {
        check(f.length == 2 && f[0] == 1 && f[1] == 2, "static field array initializer");
        ArrayInitializerInFieldDeclaration t = new ArrayInitializerInFieldDeclaration();
        check(t.g.length == 1 && "a".equals(t.g[0]), "instance field array initializer");
        check(t.h.length == 2 && t.h[1].length == 2 && t.h[1][1] == 3,
              "nested array initializer in field declaration");
        // A new instance gets a fresh array from the instance field initializer.
        ArrayInitializerInFieldDeclaration t2 = new ArrayInitializerInFieldDeclaration();
        t.g[0] = "changed";
        check("a".equals(t2.g[0]), "instance field initializer runs per instance");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
