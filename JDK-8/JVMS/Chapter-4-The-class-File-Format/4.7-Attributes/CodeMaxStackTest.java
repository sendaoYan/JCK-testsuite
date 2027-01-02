/*
 * @test
 * @summary JVMS 4.7.3: max_stack smaller than the actual operand stack depth is rejected by the verifier with VerifyError
 * @compile CodeMaxStack.jasm
 * @run main CodeMaxStackTest
 */

public class CodeMaxStackTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    public static void main(String[] args) throws Exception {
        Throwable t = null;
        try {
            Class.forName("CodeMaxStack");
        } catch (Throwable x) {
            t = x;
        }
        check(t instanceof VerifyError, "CodeMaxStack rejected with VerifyError: " + t);
        if (t != null) System.out.println("rejected with: " + t);
        System.out.println("PASS (" + passed + " assertions)");
    }
}
