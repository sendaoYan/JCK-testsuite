/*
 * @test
 * @summary JVMS 4.10.2.5: jsr/ret subroutine verification under type
 *          inference (version 49.0).  A subroutine called from two jsr sites
 *          that writes a local verifies and its result is visible after ret;
 *          reading a local with incompatible types at call sites, merging two
 *          subroutines into one ret, recursive jsr, and ret on a non-
 *          returnAddress local are rejected with VerifyError.
 * @compile JsrRetVerifyRules.jasm
 * @run main JsrRetVerifyRulesTest
 */

public class JsrRetVerifyRulesTest {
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
        expectVerifyError("JsrLocalTypeMismatch");
        expectVerifyError("JsrTwoSubsOneRet");
        expectVerifyError("JsrRecursive");
        expectVerifyError("JsrRetOnIntLocal");

        Class<?> g = Class.forName("JsrRetGood");
        java.lang.reflect.Method m = g.getMethod("twoCallSites", int.class);
        check((Integer) m.invoke(null, 0) == 42, "jsr from second call site writes local");
        check((Integer) m.invoke(null, 1) == 42, "jsr from first call site writes local");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
