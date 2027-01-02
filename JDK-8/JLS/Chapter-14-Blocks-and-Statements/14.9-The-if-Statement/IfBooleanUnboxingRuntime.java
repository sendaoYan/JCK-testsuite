/*
 * @test
 * @summary JLS 14.9.1 / 14.9.2 (Java SE 8): the Expression of an if statement
 *          may have type Boolean and is subject to unboxing conversion; if it
 *          is null, unboxing throws NullPointerException.
 * @run main IfBooleanUnboxingRuntime
 */

public class IfBooleanUnboxingRuntime {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) {
        // Null Boolean condition in if-then throws NPE.
        Boolean b = null;
        boolean caught = false;
        try {
            if (b) {
                throw new AssertionError("not reached");
            }
        } catch (NullPointerException expected) {
            caught = true;
        }
        check(caught, "if with null Boolean throws NullPointerException");

        // Boolean.TRUE / Boolean.FALSE are unboxed in if-then-else.
        Boolean t = Boolean.TRUE;
        Boolean f = Boolean.FALSE;
        int r = 0;
        if (t) r = 1; else r = 2;
        check(r == 1, "Boolean.TRUE unboxes to true");
        r = 0;
        if (f) r = 1; else r = 2;
        check(r == 2, "Boolean.FALSE unboxes to false");

        // Null Boolean in if-then-else throws NPE.
        Boolean n = null;
        caught = false;
        try {
            if (n) { r = 3; } else { r = 4; }
        } catch (NullPointerException expected) {
            caught = true;
        }
        check(caught, "if-else with null Boolean throws NullPointerException");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
