/*
 * @test
 * @summary JVMS 6.5: jsr/jsr_w push the address of the following instruction
 *          as a returnAddress, astore stores it and ret returns to that
 *          address; calling a subroutine twice executes it twice.  A version
 *          71.0 class containing jsr, and version 50.0 subroutines that load
 *          the stored returnAddress with aload or aload_<n>, are rejected
 *          with VerifyError.
 * @compile JsrSubroutineOps.jasm
 * @run main JsrSubroutineOpsTest
 */

public class JsrSubroutineOpsTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static void expectVerifyError(String name) throws Exception {
        try {
            Class.forName(name);
            throw new AssertionError(name + ": no VerifyError thrown");
        } catch (VerifyError e) {
            check(true, name + ": VerifyError");
        }
    }

    public static void main(String[] args) throws Exception {
        check(JsrSubroutineOps.jsrTwice() == 2, "jsr subroutine ran twice");
        check(JsrSubroutineOps.jsrWTwice() == 2, "jsr_w subroutine ran twice");
        expectVerifyError("JsrInV71");
        expectVerifyError("ReturnAddressAloadBad");
        expectVerifyError("ReturnAddressAloadExplicitBad");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
