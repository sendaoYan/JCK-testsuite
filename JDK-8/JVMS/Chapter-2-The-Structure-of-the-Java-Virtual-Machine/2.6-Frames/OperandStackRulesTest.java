/*
 * @test
 * @summary JVMS 2.6.2 (Java SE 8): the operand stack is empty when a frame is
 *          created; values on it must be operated on according to their types
 *          (two ints cannot be treated as a long); and a long/double value
 *          contributes two units to the operand stack depth, so two longs need
 *          max_stack >= 4.  The invalid shapes are rejected with VerifyError.
 * @compile OperandStackIaddEmpty.jasm OperandStackIntAsLong.jasm OperandStackDepthExceeded.jasm OperandStackDepthOk.jasm
 * @run main OperandStackRulesTest
 */

public class OperandStackRulesTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static void expectVerifyError(String name) throws Exception {
        try {
            Class.forName(name);
            throw new AssertionError(name + ": no VerifyError thrown");
        } catch (VerifyError expected) {
            passed++;
        } catch (ClassNotFoundException e) {
            throw new AssertionError(name + ": class not found", e);
        }
    }

    public static void main(String[] args) throws Exception {
        // The operand stack starts empty: iadd as the first instruction
        // underflows the stack.
        expectVerifyError("OperandStackIaddEmpty");

        // Two ints cannot be added as longs.
        expectVerifyError("OperandStackIntAsLong");

        // lconst_0 + lconst_1 need depth 4, so max_stack = 3 overflows.
        expectVerifyError("OperandStackDepthExceeded");

        // The same method with max_stack = 4 is valid and returns 1L.
        check(OperandStackDepthOk.ok() == 1L,
                "two longs with max_stack 4 verify and add to 1L");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
