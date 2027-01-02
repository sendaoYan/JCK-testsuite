/*
 * @test
 * @summary JLS 14.10 (Java SE 8): a disabled assert statement does nothing;
 *          neither Expression1 nor Expression2 is evaluated and execution
 *          always completes normally.
 * @run main/othervm -da AssertDisabledSemantics
 */

public class AssertDisabledSemantics {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) {
        boolean sideEffect = false;
        assert false : (sideEffect = true);   // disabled: Expression2 not evaluated
        check(!sideEffect, "Expression2 of disabled assert is not evaluated");

        boolean conditionEvaluated = false;
        assert (conditionEvaluated = true);   // disabled: Expression1 not evaluated
        check(!conditionEvaluated, "Expression1 of disabled assert is not evaluated");

        boolean after = false;
        assert false;   // disabled: does not throw
        after = true;
        check(after, "disabled assert completes normally");

        // A disabled assert never throws AssertionError.
        boolean thrown = false;
        try {
            assert false : "must not throw";
        } catch (AssertionError e) {
            thrown = true;
        }
        check(!thrown, "disabled assert does not throw AssertionError");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
