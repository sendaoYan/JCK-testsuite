/*
 * @test
 * @summary JVMS 4.10.1.9: dup/swap/pop accept only category 1 values and
 *          dup2_x2 accepts only its four type safe forms; the valid dup_x2
 *          (two forms) and dup2_x2 (four forms) stack operations verify and
 *          produce the stack layout required by the spec.
 * @compile OperandStackCategory.jasm
 * @run main OperandStackCategoryTest
 */

public class OperandStackCategoryTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void expectVerify(String cls, String msgPart) throws Exception {
        try {
            Class.forName(cls);
            check(false, cls + " was not rejected");
        } catch (VerifyError e) {
            check(msgPart == null || (e.getMessage() != null && e.getMessage().contains(msgPart)),
                    cls + " message, got: " + e.getMessage());
        }
    }

    public static void main(String[] args) throws Exception {
        expectVerify("BadDup", "Bad type on operand stack");
        expectVerify("BadPop", "Bad type on operand stack");
        expectVerify("BadSwap", "Bad type on operand stack");
        expectVerify("BadDup2X2", null);

        Class<?> c = Class.forName("StackOps");
        check(c.getMethod("dupX2F1").invoke(null).equals(1), "dup_x2 form 1");
        check(c.getMethod("dupX2F2").invoke(null).equals(7), "dup_x2 form 2");
        check(c.getMethod("dup2X2F1").invoke(null).equals(2), "dup2_x2 form 1");
        check(c.getMethod("dup2X2F2").invoke(null).equals(5L), "dup2_x2 form 2");
        check(c.getMethod("dup2X2F3").invoke(null).equals(1), "dup2_x2 form 3");
        check(c.getMethod("dup2X2F4").invoke(null).equals(7L), "dup2_x2 form 4");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
