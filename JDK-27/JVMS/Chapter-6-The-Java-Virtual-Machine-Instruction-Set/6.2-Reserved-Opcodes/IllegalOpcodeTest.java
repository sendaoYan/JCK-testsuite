/*
 * @test
 * @summary JVMS 6.2 / 4.9.1: reserved opcodes may not appear in valid class
 *          files.  Bytecode 0xFF (impdep2), 0xFE (impdep1) and 0xCA
 *          (breakpoint) in a method body must be rejected with VerifyError.
 * @compile IllegalOpcode.jasm
 * @run main IllegalOpcodeTest
 */

public class IllegalOpcodeTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final String[] BAD_CLASSES = {
        "IllegalOpcodeBreakpoint", "IllegalOpcodeImpdep1", "IllegalOpcodeImpdep2"
    };

    public static void main(String[] args) throws Exception {
        for (String name : BAD_CLASSES) {
            try {
                Class.forName(name);
                throw new AssertionError(name + ": no VerifyError thrown");
            } catch (VerifyError e) {
                check(true, name + ": VerifyError");
            }
        }
        System.out.println("PASS (" + passed + " assertions)");
    }
}
