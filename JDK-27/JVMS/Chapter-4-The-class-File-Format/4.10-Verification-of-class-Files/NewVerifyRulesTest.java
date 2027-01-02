/*
 * @test
 * @summary JVMS 4.10.1.9 "new": the operand of new must denote a class type
 *          (an array type CP entry is rejected with VerifyError), and the
 *          uninitialized(Offset) type produced by a new instruction must not
 *          already appear on the incoming operand stack (rejected with
 *          VerifyError).  A normal new/dup/invokespecial sequence executes.
 *          Note: for the re-entrant new, HotSpot reports a stack-map mismatch
 *          at the same offset, which still rejects the class with VerifyError.
 * @compile NewVerifyRules.jasm
 * @run main NewVerifyRulesTest
 */

public class NewVerifyRulesTest {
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
        expectVerifyError("NewOnArrayType");
        expectVerifyError("NewUninitAlreadyOnStack");

        Class<?> good = Class.forName("NewVerifyGood");
        Object s = good.getMethod("good").invoke(null);
        check(s instanceof String && ((String) s).isEmpty(),
                "new/dup/invokespecial/areturn produces a String instance");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
