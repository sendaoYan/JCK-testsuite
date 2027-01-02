/*
 * @test
 * @summary JLS 11.3: when an exception is thrown within a method, the caller is
 *          the method invocation expression, so control is transferred to the
 *          nearest dynamically enclosing catch clause in the caller.
 * @run main ExceptionPropagatesToCallerCatch
 */

public class ExceptionPropagatesToCallerCatch {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class TestException extends Exception {
        TestException(String s) { super(s); }
    }

    static int thrower(boolean fail) throws TestException {
        if (fail) throw new TestException("from thrower");
        return 7;
    }

    static void middle(boolean fail) throws TestException {
        thrower(fail);
    }

    public static void main(String[] args) {
        // The exception thrown by thrower is caught by the catch clause of the
        // try statement whose try block contains the invocation of thrower.
        Object caught = null;
        try {
            thrower(true);
        } catch (Exception e) {
            caught = e;
        }
        check(caught instanceof TestException, "caller catch caught exception thrown by callee");
        check("from thrower".equals(((TestException) caught).getMessage()),
              "caught the exact exception instance");

        // Through a chain of calls: the exception thrown in thrower is caught
        // by main's catch clause.
        caught = null;
        try {
            middle(true);
        } catch (TestException e) {
            caught = e;
        }
        check(caught instanceof TestException, "catch in caller catches through a call chain");

        // Normal completion is unaffected.
        int v = 0;
        try {
            v = thrower(false);
        } catch (TestException e) {
            throw new AssertionError("unexpected exception");
        }
        check(v == 7, "normal invocation result");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
