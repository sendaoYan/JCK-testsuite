/*
 * @test
 * @summary JVMS 3.10 (Java SE 8): the match-offset pairs of a lookupswitch
 *          instruction must be sorted by key; a class file whose lookupswitch
 *          has key 100 before key 0 is rejected with VerifyError.
 * @compile UnsortedLookupSwitch.jasm
 * @run main LookupSwitchOrderTest
 */

public class LookupSwitchOrderTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        boolean verifyFailed = false;
        try {
            Class.forName("UnsortedLookupSwitch");
        } catch (VerifyError expected) {
            verifyFailed = true;
        }
        check(verifyFailed, "unsorted lookupswitch keys rejected with VerifyError");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
