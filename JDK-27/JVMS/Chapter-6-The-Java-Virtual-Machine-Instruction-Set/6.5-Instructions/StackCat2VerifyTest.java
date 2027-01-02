/*
 * @test
 * @summary JVMS 6.5: pop2 form 1 discards two category-1 values; dup, pop,
 *          swap and dup_x1 applied to a category-2 (long) value are rejected
 *          with VerifyError.
 * @compile StackCat2Verify.jasm
 * @run main StackCat2VerifyTest
 */

public class StackCat2VerifyTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final String[] BAD_CLASSES = {
        "DupOnLong", "PopOnLong", "SwapOnCat2", "DupX1OnCat2"
    };

    public static void main(String[] args) throws Exception {
        check(StackCat2Verify.pop2TwoInts() == 9, "pop2 form 1 discards two ints");

        for (String name : BAD_CLASSES) {
            try {
                Class.forName(name);
                throw new AssertionError(name + ": no VerifyError thrown");
            } catch (VerifyError e) {
                check(true, name + ": VerifyError");
            }
        }

        System.out.println("PASS (" + passed + " assertions)");
    }
}
