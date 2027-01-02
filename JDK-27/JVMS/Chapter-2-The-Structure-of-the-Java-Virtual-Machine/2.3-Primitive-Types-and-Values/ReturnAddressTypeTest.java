/*
 * @test
 * @summary JVMS 2.3.3 / §jsr / 4.10: jsr/ret are the only instructions that
 *          produce and consume the returnAddress type.  A version 50.0 class
 *          runs a jsr subroutine that stores the returnAddress with astore and
 *          returns with ret; using a returnAddress as an int is rejected with
 *          VerifyError.  jsr/ret are not permitted in class files of version
 *          51.0 or later, so a version 71.0 method containing jsr is rejected
 *          with VerifyError.
 * @compile ReturnAddressType.jasm
 * @compile ReturnAddressTypeV50.jasm
 * @compile ReturnAddressTypeV50Bad.jasm
 * @run main ReturnAddressTypeTest
 */

public class ReturnAddressTypeTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        // Version 50.0: jsr pushes a returnAddress, astore stores it, ret uses it.
        Class<?> v50 = Class.forName("ReturnAddressTypeV50");
        Object result = v50.getMethod("jsrSub").invoke(null);
        check(((Integer) result).intValue() == 7,
                "v50 jsr/astore/ret returns to the caller");

        // Version 50.0: returnAddress cannot be used as an int operand.
        boolean badThrew = false;
        try {
            Class<?> bad = Class.forName("ReturnAddressTypeV50Bad");
            bad.getMethod("bad").invoke(null);
        } catch (VerifyError e) {
            badThrew = true;
        }
        check(badThrew, "v50 returnAddress used as int rejected with VerifyError");

        // Version 71.0: jsr is forbidden in class files of version >= 51.0.
        boolean threw = false;
        try {
            Class<?> c = Class.forName("ReturnAddressType");
            c.getMethod("jsrReturnAddress").invoke(null);
        } catch (VerifyError e) {
            threw = true;
        }
        check(threw, "v71 jsr rejected with VerifyError");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
