/*
 * @test
 * @summary JLS 15.23 (Java SE 8): each operand of && must be boolean or
 *          Boolean; at run time Boolean operands are unboxed, null throws
 *          NullPointerException when the operand is evaluated, and the
 *          right-hand operand is not evaluated (and not unboxed) when the
 *          left-hand operand is false.
 * @run main ConditionalAndUnboxing
 */

public class ConditionalAndUnboxing {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static boolean sideEffect(int[] counter) {
        counter[0]++;
        return true;
    }

    public static void main(String[] args) throws Exception {
        Boolean T = Boolean.TRUE;
        Boolean F = Boolean.FALSE;
        Boolean nil = null;
        check((T && true) == true, "Boolean.TRUE && true");
        check((true && T) == true, "true && Boolean.TRUE");
        check((F && true) == false, "Boolean.FALSE && true");
        check((T && F) == false, "Boolean.TRUE && Boolean.FALSE");

        // Left operand false: right operand is not evaluated, so a null
        // Boolean on the right does not throw.
        check((F && nil) == false, "false && null-Boolean short-circuits");

        int[] count = { 0 };
        boolean r = false && sideEffect(count);
        check(!r && count[0] == 0, "right operand not evaluated when left is false");
        count[0] = 0;
        r = true && sideEffect(count);
        check(r && count[0] == 1, "right operand evaluated when left is true");

        boolean npeLeft = false;
        try {
            boolean z = nil && true;
        } catch (NullPointerException e) {
            npeLeft = true;
        }
        check(npeLeft, "null Boolean left operand is unboxed and throws NullPointerException");

        boolean npeRight = false;
        try {
            boolean z = true && nil;
        } catch (NullPointerException e) {
            npeRight = true;
        }
        check(npeRight, "null Boolean right operand is unboxed and throws NullPointerException");

        boolean npeRightBoxed = false;
        try {
            boolean z = T && nil;
        } catch (NullPointerException e) {
            npeRightBoxed = true;
        }
        check(npeRightBoxed, "Boolean left true unboxes, then null right throws");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
