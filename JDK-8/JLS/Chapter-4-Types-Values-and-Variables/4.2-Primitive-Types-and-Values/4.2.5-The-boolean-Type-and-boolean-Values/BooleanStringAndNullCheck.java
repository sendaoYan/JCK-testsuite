/*
 * @test
 * @summary JLS 4.2.5 (Java SE 8): string concatenation converts a boolean to
 *          "true" or "false"; an object reference obj can be converted to a
 *          boolean by the expression obj != null.
 * @run main BooleanStringAndNullCheck
 */

public class BooleanStringAndNullCheck {
    static int passed;
    static void check(boolean c, String what) {
        if (c) { passed++; } else { throw new AssertionError("check failed: " + what); }
    }

    static boolean toBool(Object o) {
        return o != null;
    }

    public static void main(String[] args) {
        check("true".equals("" + true), "true to String");
        check("false".equals("" + false), "false to String");
        check("xtrue".equals("x" + true), "concat boolean");
        check(toBool(new Object()), "non-null reference is true");
        check(!toBool(null), "null reference is false");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
