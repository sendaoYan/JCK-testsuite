/*
 * @test
 * @summary JVMS 4.10.1.7 store instructions: the popped value must match the
 *          instruction's Type (int into astore or lstore is rejected with
 *          VerifyError), writing local n invalidates a two-slot value at n-1,
 *          and writing a two-slot value at n sets n+1 to top.  Legal stores
 *          including subtype-to-supertype execute normally.
 * @compile StoreLocalVerifyRules.jasm
 * @run main StoreLocalVerifyRulesTest
 */

public class StoreLocalVerifyRulesTest {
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
        expectVerifyError("AstoreOnInt");
        expectVerifyError("LstoreOnInt");
        expectVerifyError("StoreIntInvalidatesLong");
        expectVerifyError("StoreLongSetsSecondTop");

        Class<?> g = Class.forName("StoreLocalGood");
        check((Integer) g.getMethod("overwriteSecondHalf", long.class)
                .invoke(null, 0x1122334455667788L) == 0x55667788,
                "istore_1 overwrites the second half of a long");
        check((Long) g.getMethod("longRoundTrip", long.class)
                .invoke(null, 0x123456789ABCDEF0L) == 0x123456789ABCDEF0L,
                "two-slot store/load round-trip");
        check("abc".equals(g.getMethod("storeSubtype", String.class)
                .invoke(null, "abc")), "String stored into Object local");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
