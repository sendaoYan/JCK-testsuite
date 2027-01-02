/*
 * @test
 * @summary JVMS 2.6.1 (Java SE 8): a long or double value occupies two
 *          consecutive local variables and may only be addressed through the
 *          lesser index.  Loading from the second local (n+1) is rejected;
 *          storing into n+1 is allowed but invalidates local n, so a later
 *          load of n is rejected; the first slot n need not be even.
 * @compile LongDoubleSlotsSecondHalf.jasm LongDoubleSlotsInvalidate.jasm LongDoubleSlotsStoreSecond.jasm LongDoubleSlotsOdd.jasm
 * @run main LocalVariableSlotsTest
 */

public class LocalVariableSlotsTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static void expectVerifyError(String name) throws Exception {
        try {
            Class.forName(name);
            throw new AssertionError(name + ": no VerifyError thrown");
        } catch (VerifyError expected) {
            passed++;
        } catch (ClassNotFoundException e) {
            throw new AssertionError(name + ": class not found", e);
        }
    }

    public static void main(String[] args) throws Exception {
        // (J)I iload_1: loading from the second half of the long is rejected.
        expectVerifyError("LongDoubleSlotsSecondHalf");

        // (J)J istore_1; lload_0: storing into n+1 invalidates local n, so
        // loading the long through n is rejected.
        expectVerifyError("LongDoubleSlotsInvalidate");

        // Storing into n+1 and then reading n+1 as an int is allowed.
        check(LongDoubleSlotsStoreSecond.storeThenRead(0x1122334455667788L) == 0x55667788,
                "storing into n+1 is allowed and visible as an int");

        // The first slot may be odd: local 0 holds the int, the long is in
        // slots 1 and 2.
        check(LongDoubleSlotsOdd.sum(5, 8L) == 13L,
                "long may start at odd slot 1 in (IJ)J");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
