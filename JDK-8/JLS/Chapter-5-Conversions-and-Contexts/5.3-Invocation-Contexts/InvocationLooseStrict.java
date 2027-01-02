/*
 * @test
 * @summary JLS 5.3 (Java SE 8): loose invocation contexts are used only when
 *          no applicable declaration is found using strict invocation
 *          contexts, so m(1) selects m(int) over m(Integer). Loose contexts
 *          also allow boxing followed by widening reference conversion; an
 *          unboxing conversion of a null argument throws NullPointerException.
 * @run main InvocationLooseStrict
 */

public class InvocationLooseStrict {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int pick(int x) { return 1; }
    static int pick(Integer x) { return 2; }
    static int unbox(Integer x) { return x; }
    static String boxWiden(Object o) { return "Object"; }
    static String boxWidenRef(Number n) { return "Number"; }

    public static void main(String[] args) {
        // Strict context (identity/widening) is tried before loose boxing.
        check(pick(1) == 1, "m(1) selects m(int) in strict context");
        check(pick(Integer.valueOf(1)) == 2, "m(Integer) selects m(Integer) by identity");

        // Boxing followed by widening reference conversion.
        check(boxWiden(1).equals("Object"), "int -> Integer -> Object");
        check(boxWidenRef(1).equals("Number"), "int -> Integer -> Number");

        // Unboxing a null argument throws NullPointerException.
        try {
            unbox(null);
            throw new AssertionError("expected NullPointerException");
        } catch (NullPointerException expected) {
            passed++;
        }

        System.out.println("PASS (" + passed + " assertions)");
    }
}
