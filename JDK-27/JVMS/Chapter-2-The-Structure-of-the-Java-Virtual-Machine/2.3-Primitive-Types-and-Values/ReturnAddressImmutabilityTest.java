/*
 * @test
 * @summary JVMS 2.3.3: returnAddress values are produced by jsr and consumed
 *          by ret and cannot be modified or used as another type by the
 *          running program.  In a version 50.0 class file, using a stored
 *          returnAddress as the putfield value operand is rejected with
 *          VerifyError.
 * @compile ReturnAddressTypeV50Putfield.jasm
 * @run main ReturnAddressImmutabilityTest
 */

public class ReturnAddressImmutabilityTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        Throwable t = null;
        try {
            Class.forName("ReturnAddressTypeV50Putfield", true,
                    ReturnAddressImmutabilityTest.class.getClassLoader());
        } catch (Throwable e) {
            t = e;
        }
        check(t instanceof VerifyError,
                "returnAddress used as putfield value rejected with VerifyError (got " + t + ")");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
