/*
 * @test
 * @summary JVMS 4.9.1: an instruction whose opcode is undefined (the reserved
 *          opcode 0xCA) must not appear in the code array; a class file that
 *          contains it is rejected when linked with VerifyError or
 *          ClassFormatError (4.9.1 does not prescribe the error type).
 * @compile IllegalOpcode.jasm
 * @run main IllegalOpcodeTest
 */

public class IllegalOpcodeTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    public static void main(String[] args) throws Exception {
        Throwable t = null;
        try {
            Class.forName("IllegalOpcode");
        } catch (Throwable x) {
            t = x;
        }
        check(t instanceof VerifyError || t instanceof ClassFormatError,
                "IllegalOpcode rejected with VerifyError or ClassFormatError: " + t);
        if (t != null) System.out.println("rejected with: " + t);
        System.out.println("PASS (" + passed + " assertions)");
    }
}
