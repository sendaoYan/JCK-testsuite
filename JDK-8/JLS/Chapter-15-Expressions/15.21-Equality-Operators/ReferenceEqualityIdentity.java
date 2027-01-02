/*
 * @test
 * @summary JLS 15.21.3 (Java SE 8): == / != on reference operands test object
 *          identity; null compares equal to null; two distinct String objects
 *          with the same contents are not == even when one is a literal.
 * @run main ReferenceEqualityIdentity
 */

public class ReferenceEqualityIdentity {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        String s = null;
        check(s == null, "null String variable == null");
        check((String) null == null, "cast null == null");
        check(!(null != s), "null is not unequal to null");

        String lit = "x";
        String obj = new String("x");
        check(lit == "x", "string literal == same literal");
        check(obj != lit, "new String(\"x\") is a distinct object from \"x\"");
        check(obj != "x", "new String(\"x\") is a distinct object from literal");
        check(obj.equals(lit), "distinct Strings compare equal with equals");

        Object o1 = new Object();
        Object o2 = new Object();
        check(o1 == o1, "reference equals itself");
        check(o1 != o2, "distinct objects are != ");
        check(null != o1, "non-null object is unequal to null");

        int[] a = new int[1];
        int[] b = new int[1];
        check(a == a, "array equals itself");
        check(a != b, "distinct arrays are !=");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
