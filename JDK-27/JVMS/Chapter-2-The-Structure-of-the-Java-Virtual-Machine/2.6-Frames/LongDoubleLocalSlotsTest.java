/*
 * @test
 * @summary JVMS 2.6.1: a long/double occupies two consecutive local variables
 *          and is addressed only by the lesser index.  The lesser index need
 *          not be even (long in odd slots 1-2 is loaded with lload_1); storing
 *          into n+1 invalidates n and a subsequent load of n as long is
 *          rejected; loading the second slot through lload_1 is rejected;
 *          storing into n+1 and reading it as int is allowed.
 * @compile LongDoubleLocalSlots.jasm
 * @run main LongDoubleLocalSlotsTest
 */

public class LongDoubleLocalSlotsTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static Throwable loadError(String name) {
        try {
            Class.forName(name, true, LongDoubleLocalSlotsTest.class.getClassLoader());
            return null;
        } catch (Throwable t) {
            return t;
        }
    }

    public static void main(String[] args) throws Exception {
        // (a) long in the odd slots 1-2, addressed with lload_1: 10 + 3 == 13.
        Class<?> odd = Class.forName("LongOddSlot");
        Object r = odd.getMethod("m", int.class, long.class).invoke(null, 3, 10L);
        check(r.equals(13L), "lload_1 reads a long in odd slots 1-2 (got " + r + ")");

        // (b) istore_1 invalidates the long at 0; lload_0 is rejected.
        Throwable t = loadError("LongInvalidated");
        check(t instanceof VerifyError,
                "loading local n after storing into n+1 rejected with VerifyError (got " + t + ")");

        // (c) loading the second slot of a long through lload_1 is rejected.
        t = loadError("LongLoadHigh");
        check(t instanceof VerifyError,
                "loading the second slot of a long rejected with VerifyError (got " + t + ")");

        // (d) n+1 can be stored into and read as int.
        Class<?> high = Class.forName("LongStoreHigh");
        Object ok = high.getMethod("ok", long.class).invoke(null, 5L);
        check(ok.equals(7), "storing into slot n+1 is allowed (got " + ok + ")");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
