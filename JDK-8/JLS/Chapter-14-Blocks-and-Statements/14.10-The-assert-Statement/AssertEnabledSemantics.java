/*
 * @test
 * @summary JLS 14.10 (Java SE 8): an enabled assert evaluates Expression1 and
 *          throws AssertionError if it is false; without Expression2 the
 *          AssertionError has no detail message (null); with Expression2 the
 *          resulting value is the detail message and Expression2 is evaluated
 *          only when Expression1 is false.
 * @run main/othervm -ea AssertEnabledSemantics
 */

public class AssertEnabledSemantics {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) {
        assert true;   // enabled and true: completes normally
        assert 1 + 1 == 2 : "true condition";

        // No Expression2: AssertionError has a null detail message.
        boolean caught = false;
        try {
            assert false;
        } catch (AssertionError e) {
            caught = true;
            check(e.getMessage() == null, "no detail message gives null getMessage()");
        }
        check(caught, "assert false throws AssertionError");

        // Expression2 provides the detail message.
        caught = false;
        try {
            assert false : "boom";
        } catch (AssertionError e) {
            caught = true;
            check("boom".equals(e.getMessage()), "String detail message");
        }
        check(caught, "assert false with detail throws AssertionError");

        // Non-String Expression2 value becomes the detail message.
        caught = false;
        try {
            assert false : 42;
        } catch (AssertionError e) {
            caught = true;
            check("42".equals(e.getMessage()), "non-String detail message converted");
        }
        check(caught, "assert false : 42 throws AssertionError");

        // Expression2 is not evaluated when Expression1 is true.
        boolean detailEvaluated = false;
        assert true : (detailEvaluated = true);
        check(!detailEvaluated, "Expression2 not evaluated when condition true");

        // Boolean Expression1 is unboxed.
        Boolean cond = Boolean.TRUE;
        assert cond;
        caught = false;
        try {
            Boolean falseCond = Boolean.FALSE;
            assert falseCond : "boxed false";
        } catch (AssertionError e) {
            caught = true;
            check("boxed false".equals(e.getMessage()), "Boolean condition unboxed");
        }
        check(caught, "Boolean false condition throws AssertionError");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
