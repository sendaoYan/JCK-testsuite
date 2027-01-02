/*
 * @test
 * @summary JLS 4.2.5: string concatenation converts a boolean to "true" or
 *          "false"; the idiom o != null converts a reference to boolean.
 * @run main BooleanStringAndNullCheck
 */

public class BooleanStringAndNullCheck {
    static boolean toBool(Object o) {
        return o != null;
    }

    public static void main(String[] args) {
        if (!("" + true).equals("true")) throw new AssertionError("true to String");
        if (!("" + false).equals("false")) throw new AssertionError("false to String");
        if (!("x" + true).equals("xtrue")) throw new AssertionError("concat boolean");

        if (!toBool(new Object())) throw new AssertionError("non-null reference is true");
        if (toBool(null)) throw new AssertionError("null reference is false");

        System.out.println("PASS");
    }
}
