/*
 * @test
 * @summary JVMS 4.10.2.4: a newly created object must be initialized once
 *          before use and may not be initialized twice; in <init> only fields
 *          declared in the current class may be assigned before super.<init>;
 *          an exception handler covering an <init> invocation in a
 *          constructor must not return normally or use the uninitialized this.
 *          All violations are rejected with VerifyError; assigning an own
 *          field before super.<init> is accepted.
 * @compile InitNewVerifyRules.jasm
 * @run main InitNewVerifyRulesTest
 */

public class InitNewVerifyRulesTest {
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
        expectVerifyError("InitSuperTwice");
        expectVerifyError("InitSuperFieldBeforeSuper");
        expectVerifyError("InitHandlerReturns");
        expectVerifyError("InitHandlerUsesThis");
        expectVerifyError("InitUseBeforeInit");
        expectVerifyError("InitTwice");
        expectVerifyError("InitReturnUninitialized");

        Class<?> good = Class.forName("InitOwnFieldBeforeSuper");
        Object inst = good.newInstance();
        check(good.getField("own").getInt(inst) == 9,
                "putfield of own field before super.<init> is accepted and visible");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
