/*
 * @test
 * @summary JVMS 4.9.2: structural constraints on code -- athrow requires a
 *          Throwable, catch_type must be a Throwable subclass, aastore needs
 *          reference operands, paths joining at an instruction must have equal
 *          stack depth, long/double local pairs cannot be split, a constructor
 *          must invoke another <init> before returning, and an uninitialized
 *          new-reference copied to a local is unusable in an exception handler.
 * @compile StructuralConstraints.jasm
 * @run main StructuralConstraintsTest
 */

public class StructuralConstraintsTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void expectVerify(String cls, String msgPart) throws Exception {
        try {
            Class.forName(cls);
            check(false, cls + " was not rejected");
        } catch (VerifyError e) {
            check(e.getMessage() != null && e.getMessage().contains(msgPart),
                    cls + " message contains '" + msgPart + "', got: " + e.getMessage());
        }
    }

    public static void main(String[] args) throws Exception {
        expectVerify("AthrowNotThrowable", "Bad type on operand stack");
        expectVerify("CatchTypeString", "Catch type is not a subclass of Throwable");
        expectVerify("AastoreInt", "Bad type on operand stack");
        expectVerify("JoinDepthMismatch", "Instruction type does not match stack map");
        expectVerify("CtorNoSuper", "Constructor must call super() or this() before return");
        expectVerify("HandlerUninit", "Bad local variable type");
        expectVerify("LongSlotSplit", "Bad local variable type");
        expectVerify("DoubleSlotSplit", "Bad local variable type");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
