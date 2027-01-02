/*
 * @test
 * @summary JVMS 4.10.1.9 checkcast/instanceof and getstatic/putstatic:
 *          checkcast/instanceof need a reference operand (an int is rejected
 *          with VerifyError), putstatic must match the field type (storing a
 *          long into an int field is rejected with VerifyError); checkcast of
 *          an array class, instanceof of an interface, and getstatic followed
 *          by iadd execute normally.
 * @compile CheckcastStaticVerifyRules.jasm
 * @run main CheckcastStaticVerifyRulesTest
 */

public class CheckcastStaticVerifyRulesTest {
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
        expectVerifyError("CheckcastOnInt");
        expectVerifyError("InstanceofOnInt");
        expectVerifyError("PutstaticWrongType");

        Class<?> g = Class.forName("CheckcastStaticGood");
        int[] arr = new int[] { 1, 2 };
        Object cast = g.getMethod("castArr", Object.class).invoke(null, arr);
        check(cast == arr, "checkcast [I accepts an int[]");
        check(g.getMethod("castArr", Object.class).invoke(null, (Object) null) == null,
                "checkcast [I accepts null");

        Runnable r = new Runnable() { public void run() { } };
        check((Integer) g.getMethod("isRunnable", Object.class).invoke(null, r) == 1,
                "instanceof interface returns 1 for an implementation");
        check((Integer) g.getMethod("isRunnable", Object.class).invoke(null, "x") == 0,
                "instanceof interface returns 0 for an unrelated class");

        check((Integer) g.getMethod("setGet", int.class).invoke(null, 41) == 42,
                "putstatic/getstatic/iadd round-trip");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
