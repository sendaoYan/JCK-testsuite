/*
 * @test
 * @summary JVMS 2.3.3/4.9.1/4.10.1.9: the returnAddress type is produced and
 *          consumed only by jsr/jsr_w/ret.  The type-checking rules of
 *          4.10.1.9 define no rule for jsr/ret and 4.9.1 forbids jsr and
 *          jsr_w in class files of version 51.0 or later, so a v52 method
 *          using jsr is rejected with VerifyError.  A version 50.0 class may
 *          still execute jsr/ret, but a returnAddress value cannot be used as
 *          an int operand and that is rejected with VerifyError.
 * @compile ReturnAddressType.jasm ReturnAddressTypeV50.jasm ReturnAddressTypeIntOperand.jasm
 * @run main ReturnAddressTypeTest
 */

public class ReturnAddressTypeTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        // Version 52.0 class containing jsr: forbidden by JVMS 4.9.1.
        boolean threw = false;
        try {
            Class<?> c = Class.forName("ReturnAddressType");
            c.getMethod("jsrReturnAddress").invoke(null);
        } catch (VerifyError e) {
            threw = true;
        }
        check(threw, "jsr in a version 52.0 class rejected with VerifyError");

        // Version 50.0 class: jsr pushes a returnAddress, ret returns to it.
        Class<?> v50 = Class.forName("ReturnAddressTypeV50");
        check(((Integer) v50.getMethod("jsrRet").invoke(null)).intValue() == 7,
                "version 50.0 jsr/ret subroutine returns to the caller");

        // Version 50.0 class: returnAddress used as an int operand (iadd).
        boolean badThrew = false;
        try {
            Class.forName("ReturnAddressTypeIntOperand");
        } catch (VerifyError e) {
            badThrew = true;
        }
        check(badThrew, "returnAddress used as int operand rejected with VerifyError");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
