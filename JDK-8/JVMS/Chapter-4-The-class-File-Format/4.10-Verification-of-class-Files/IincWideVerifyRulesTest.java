/*
 * @test
 * @summary JVMS 4.10.1.9 iinc/wide: iinc requires an int local (a long or an
 *          unassigned local is rejected with VerifyError), and wide follows
 *          the rules of the widened instruction (wide iload on a long local
 *          is rejected).  Wide iload/istore/lload/lstore/iinc at local index
 *          300 execute normally.
 * @compile IincWideVerifyRules.jasm
 * @run main IincWideVerifyRulesTest
 */

public class IincWideVerifyRulesTest {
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
        expectVerifyError("IincOnLongLocal");
        expectVerifyError("IincOnUnassignedLocal");
        expectVerifyError("IincWideOnLongLocal");
        expectVerifyError("WideIloadOnLongLocal");

        Class<?> g = Class.forName("IincWideGood");
        check((Integer) g.getMethod("wideInt", int.class).invoke(null, 17) == 17,
                "wide iload/istore at index 300");
        check((Long) g.getMethod("wideLong", long.class).invoke(null, 123456789012L) == 123456789012L,
                "wide lload/lstore at index 300");
        check((Integer) g.getMethod("wideIinc", int.class).invoke(null, 10) == 15,
                "wide iinc at index 300 increments by 5");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
