/*
 * @test
 * @summary JVMS 4.9: a store/load of a local whose index exceeds max_locals-1 is rejected by the verifier with VerifyError
 * @compile LocalVariableOverflow.jasm
 * @run main LocalVariableOverflowTest
 */

public class LocalVariableOverflowTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    public static void main(String[] args) throws Exception {
        Throwable t = null;
        try {
            Class.forName("LocalVariableOverflow");
        } catch (Throwable x) {
            t = x;
        }
        check(t instanceof VerifyError, "LocalVariableOverflow rejected with VerifyError: " + t);
        if (t != null) System.out.println("rejected with: " + t);
        System.out.println("PASS (" + passed + " assertions)");
    }
}
