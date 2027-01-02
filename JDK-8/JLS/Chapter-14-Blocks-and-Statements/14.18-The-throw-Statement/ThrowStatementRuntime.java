/*
 * @test
 * @summary JLS 14.18 (Java SE 8): throwing the null reference throws a
 *          NullPointerException; evaluating the expression of a throw statement
 *          abruptly propagates that exception instead; any finally clauses of
 *          enclosing try statements execute as control is transferred outward.
 * @run main ThrowStatementRuntime
 */

public class ThrowStatementRuntime {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    static class CustomException extends Exception {
        CustomException(String msg) { super(msg); }
    }

    static CustomException factory() throws CustomException {
        throw new CustomException("from factory");
    }

    public static void main(String[] args) {
        // throw null (null type) throws NullPointerException.
        Object t = null;
        boolean caughtNpe = false;
        try {
            throw (RuntimeException) t;
        } catch (NullPointerException expected) {
            caughtNpe = true;
        }
        check(caughtNpe, "throw of null reference throws NullPointerException");

        // throw null literal also throws NullPointerException.
        caughtNpe = false;
        try {
            throw null;
        } catch (NullPointerException expected) {
            caughtNpe = true;
        }
        check(caughtNpe, "throw null throws NullPointerException");

        // finally runs before the thrown exception is caught.
        final boolean[] ran = { false };
        boolean caught = false;
        try {
            try {
                throw new RuntimeException("boom");
            } finally {
                ran[0] = true;
            }
        } catch (RuntimeException e) {
            caught = "boom".equals(e.getMessage());
        }
        check(ran[0] && caught, "finally executes and exception propagates");

        // If evaluation of the Expression completes abruptly, the throw
        // statement completes abruptly for that reason.
        try {
            throw factory();
        } catch (CustomException e) {
            check("from factory".equals(e.getMessage()),
                    "exception from expression evaluation propagates");
        }
    }
}
