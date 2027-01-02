/*
 * @test
 * @summary JLS 15.9.3 (Java SE 8): a constructor is chosen using the method
 *          invocation overload resolution process; a variable arity
 *          constructor applies to invocations with any number of compatible
 *          arguments, and the most specific constructor is chosen.
 * @run main VarargsConstructor
 */

public class VarargsConstructor {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class V {
        final int n;
        V(int... xs) { n = xs.length; }
    }

    static class O {
        final String tag;
        O(Object o) { tag = "Object"; }
        O(String s) { tag = "String"; }
    }

    public static void main(String[] args) {
        check(new V(1, 2, 3).n == 3, "variable arity constructor with three arguments");
        check(new V().n == 0, "variable arity constructor with zero arguments");
        check(new V(new int[]{4, 5}).n == 2, "variable arity constructor with an array argument");
        check("String".equals(new O("s").tag), "most specific constructor (String) chosen");
        check("Object".equals(new O(1).tag), "fallback constructor (Object) chosen for an Integer argument");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
