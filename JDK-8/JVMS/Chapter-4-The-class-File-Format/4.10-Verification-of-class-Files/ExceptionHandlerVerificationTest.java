/*
 * @test
 * @summary JVMS 4.10.1.6: an exception handler is legal only if Start < End,
 *          instructions exist at Start/End, the handler has a stack map frame
 *          at its target, and the catch class is assignable to Throwable.
 *          A handler inside <init> covering an invokespecial <init> must not
 *          return normally.  Illegal handlers are rejected with VerifyError;
 *          a well-formed Exception handler verifies and executes.
 * @compile ExcHandlerCatchString.jasm ExcHandlerNoFrame.jasm ExcHandlerInitReturn.jasm ExcHandlerGood.jasm
 * @run main ExceptionHandlerVerificationTest
 */

public class ExceptionHandlerVerificationTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    // JVMS 4.10.1.6 requires illegal exception handlers to be rejected with
    // VerifyError.  The VerifyError message text is not specified by the JVMS
    // and drifts across JDK builds (e.g. "Bad <init> method call" on 8u372 vs
    // "Stack map does not match ..." on 8u502), so only the exception type is
    // asserted, not the message.
    static void expectVerify(String name) throws Exception {
        try {
            Class.forName(name);
            throw new AssertionError(name + ": no VerifyError thrown");
        } catch (VerifyError e) {
            passed++;
        }
    }

    public static void main(String[] args) throws Exception {
        expectVerify("ExcHandlerCatchString");
        expectVerify("ExcHandlerNoFrame");
        expectVerify("ExcHandlerInitReturn");

        // Positive: legal Exception handler verifies and runs.
        Class<?> good = Class.forName("ExcHandlerGood");
        good.getMethod("m").invoke(null);
        passed++;

        System.out.println("PASS (" + passed + " assertions)");
    }
}
