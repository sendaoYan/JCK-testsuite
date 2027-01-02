/*
 * @test
 * @summary JVMS 4.10.1.7: writing a long marks the next local slot as
 *          long_2nd; overwriting either slot of a long pair invalidates the
 *          other, so reading the second slot as int or reading the pair after
 *          overwriting the second slot is rejected with VerifyError.
 * @compile LongLocalSlotInvalidation.jasm
 * @run main LongLocalSlotInvalidationTest
 */

public class LongLocalSlotInvalidationTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void expectVerify(String cls) throws Exception {
        try {
            Class.forName(cls);
            check(false, cls + " was not rejected");
        } catch (VerifyError e) {
            check(e.getMessage() != null && e.getMessage().contains("Bad local variable type"),
                    cls + " message, got: " + e.getMessage());
        }
    }

    public static void main(String[] args) throws Exception {
        expectVerify("LongSecond");
        expectVerify("LongOverwrite");
        expectVerify("LongStoreThenLoad");

        Class<?> c = Class.forName("LongGood");
        Object r = c.getMethod("good", long.class).invoke(null, 7L);
        check(r.equals(Long.valueOf(7L)), "long round-trip returns 7, got " + r);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
