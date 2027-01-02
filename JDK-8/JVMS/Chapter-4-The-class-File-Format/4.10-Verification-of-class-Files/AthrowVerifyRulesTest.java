/*
 * @test
 * @summary JVMS 4.10.1.9 "athrow": the operand must match Throwable, and the
 *          handler incoming type state must have the sole exception class on
 *          the operand stack (locals/flags merged from the protected code).
 *          An int athrow, a handler frame with an empty stack, and a handler
 *          frame with an int stack are rejected with VerifyError; a handler
 *          frame with the exception class and an assignable local type passes.
 * @compile AthrowVerifyRules.jasm
 * @run main AthrowVerifyRulesTest
 */

public class AthrowVerifyRulesTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static void expectVerifyError(String name) {
        try {
            Class.forName(name);
            throw new AssertionError(name + ": no VerifyError thrown");
        } catch (VerifyError e) {
            passed++;
        } catch (Throwable t) {
            throw new AssertionError(name + ": expected VerifyError but got "
                    + t.getClass().getName() + ": " + t.getMessage(), t);
        }
    }

    public static void main(String[] args) throws Exception {
        expectVerifyError("AthrowOnInt");
        expectVerifyError("AthrowHandlerEmptyStack");
        expectVerifyError("AthrowHandlerIntStack");

        Class<?> good = Class.forName("AthrowHandlerGood");
        java.lang.reflect.Method m = good.getMethod("handle", String.class, int.class);
        check((Integer) m.invoke(null, "abc", 11) == 11,
                "handler frame with Exception stack and assignable local executes");
        check((Integer) m.invoke(null, "xyz", 12) == 12,
                "handler frame works for another String receiver");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
