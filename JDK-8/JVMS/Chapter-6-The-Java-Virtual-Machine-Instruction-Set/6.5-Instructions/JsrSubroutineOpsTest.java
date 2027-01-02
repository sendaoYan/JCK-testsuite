/*
 * @test
 * @summary JVMS 6.5: jsr/jsr_w push the address of the following instruction
 *          and ret returns to it (calling a subroutine twice executes it
 *          twice); wide ret uses a 16-bit local index; nested jsr works;
 *          loading a returnAddress local with aload/aload_<n> and using jsr in
 *          a version 52.0 class are rejected with VerifyError.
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
        check(JsrSubroutineOps.wideRet() == 7, "wide ret restored pc to the return address");
        check(JsrSubroutineOps.nested() == 1, "nested jsr returned through both subroutines");

        expectVerifyError("ReturnAddressAloadBad");
        expectVerifyError("ReturnAddressAloadExplicitBad");
        expectVerifyError("JsrInV52");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
