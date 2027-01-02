/*
 * @test
 * @summary JLS 15.25 (Java SE 8): the first operand of the conditional operator
 *          may be of type Boolean; at run time unboxing conversion is performed
 *          on it, so a null Boolean condition throws NullPointerException.
 * @run main ConditionalBooleanConditionUnboxed
 */

public class ConditionalBooleanConditionUnboxed {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        Boolean t = Boolean.TRUE;
        Boolean f = Boolean.FALSE;
        int a = t ? 1 : 2;
        int b = f ? 1 : 2;
        check(a == 1, "Boolean true condition selects second operand");
        check(b == 2, "Boolean false condition selects third operand");

        Boolean nil = null;
        boolean npe = false;
        try {
            int y = nil ? 1 : 2;
        } catch (NullPointerException e) {
            npe = true;
        }
        check(npe, "null Boolean condition is unboxed and throws NullPointerException");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
