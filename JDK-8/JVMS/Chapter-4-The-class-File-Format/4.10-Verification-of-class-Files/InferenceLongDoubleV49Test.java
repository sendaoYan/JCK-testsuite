/*
 * @test
 * @summary JVMS 4.10.2.3: in type inference long/double at local n reserve
 *          n+1 and writing n+1 invalidates n; writing a long at n makes n+1
 *          unusable; pop/dup on a long or double fail; pop2/dup2 on a
 *          category-2 value succeed.  All version 49.0 cases are verified by
 *          inference; the version 52.0 pop-on-long contrast is rejected by
 *          type checking as well.
 * @compile InferenceLongDoubleV49.jasm
 * @run main InferenceLongDoubleV49Test
 */

public class InferenceLongDoubleV49Test {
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
        expectVerifyError("V49LongInvalidation1");
        expectVerifyError("V49LongInvalidation2");
        expectVerifyError("V49LongPop");
        expectVerifyError("V49LongDup");
        expectVerifyError("V49DoublePop");
        expectVerifyError("V49DoubleDup");
        expectVerifyError("V52LongPop");

        Class<?> g = Class.forName("V49LongDoubleGood");
        check(g.getMethod("pop2Long").invoke(null) == null,
                "v49 lconst_0; pop2; return verifies");
        check(g.getMethod("dup2Long").invoke(null) == null,
                "v49 lconst_0; dup2; pop2; pop2; return verifies");
        check(g.getMethod("pop2Double").invoke(null) == null
                && g.getMethod("dup2Double").invoke(null) == null,
                "v49 double pop2/dup2 forms verify");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
