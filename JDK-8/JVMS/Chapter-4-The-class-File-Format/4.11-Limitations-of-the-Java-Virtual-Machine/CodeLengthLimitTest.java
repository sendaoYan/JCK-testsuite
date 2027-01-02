/*
 * @test
 * @summary JVMS 4.11: the length of a method's code array must be less than
 *          65536 bytes.  A method whose code array has exactly 65536 bytes
 *          (65535 nop instructions plus a return) - the smallest length over
 *          the limit - is rejected with ClassFormatError when loaded.
 * @compile BigCode.jasm
 * @run main CodeLengthLimitTest
 */

public class CodeLengthLimitTest {
    public static void main(String[] args) throws Exception {
        try {
            Class.forName("BigCode");
            throw new AssertionError("oversized code array not rejected");
        } catch (ClassFormatError e) {
            // expected per JVMS 4.11
        }

        System.out.println("PASS");
    }
}
