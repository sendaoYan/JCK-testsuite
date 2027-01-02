/*
 * @test
 * @summary JLS 15.7.2 (Java SE 8): every operand of an operator is fully
 *          evaluated before the operation is performed; for integer division
 *          and remainder an ArithmeticException is thrown only after both
 *          operands have been evaluated normally (Example 15.7.2-1).
 * @run main OperandsEvaluatedBeforeDivision
 */

public class OperandsEvaluatedBeforeDivision {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int loseBig() throws Exception {
        throw new Exception("Shuffle off to Buffalo!");
    }

    public static void main(String[] args) {
        int divisor = 0;
        try {
            int i = 1 / (divisor * loseBig());
            check(false, "division unexpectedly completed: " + i);
        } catch (ArithmeticException e) {
            check(false, "ArithmeticException thrown before right operand completed: " + e);
        } catch (Exception e) {
            check(e.getMessage().contains("Buffalo"), "right operand exception propagates: " + e);
        }

        try {
            int i = 1 % (divisor * loseBig());
            check(false, "remainder unexpectedly completed: " + i);
        } catch (ArithmeticException e) {
            check(false, "ArithmeticException thrown before right operand completed: " + e);
        } catch (Exception e) {
            check(e.getMessage().contains("Buffalo"), "right operand exception propagates for %: " + e);
        }

        System.out.println("PASS (" + passed + " assertions)");
    }
}
