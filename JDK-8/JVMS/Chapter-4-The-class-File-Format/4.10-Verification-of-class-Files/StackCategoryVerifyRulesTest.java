/*
 * @test
 * @summary JVMS 4.10.1.9 pop/pop2/dup family: category-1 and category-2 forms
 *          must match exactly.  pop on a long, pop2 on one int, dup on a long,
 *          dup2/dup_x1 on one int, dup_x2 on two ints, and mismatched
 *          dup2_x1/dup2_x2 stacks are rejected with VerifyError; every legal
 *          form executes with the specified stack effect.
 * @compile StackCategoryVerifyRules.jasm
 * @run main StackCategoryVerifyRulesTest
 */

public class StackCategoryVerifyRulesTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static void expectVerifyError(String name) {
        try {
            Class.forName(name);
            throw new AssertionError(name + ": no VerifyError thrown");
        } catch (VerifyError e) {
            passed++;
        } catch (Throwable t) {
            throw new AssertionError(name + ": expected VerifyError but got "
                    + t.getClass().getName() + ": " + t.getMessage(), t);
        }
    }

    public static void main(String[] args) throws Exception {
        expectVerifyError("PopOnLong");
        expectVerifyError("Pop2OnInt");
        expectVerifyError("DupOnLong");
        expectVerifyError("Dup2OnSingleInt");
        expectVerifyError("DupX1OnSingleInt");
        expectVerifyError("DupX2OnTwoInts");
        expectVerifyError("Dup2X1Invalid");
        expectVerifyError("Dup2X2Invalid");

        Class<?> g = Class.forName("StackCategoryGood");
        check((Integer) g.getMethod("pops").invoke(null) == 9, "pop/pop2 positive forms");
        check((Integer) g.getMethod("dupCat1").invoke(null) == 10, "dup cat1");
        check((Integer) g.getMethod("dupX1").invoke(null) == 212, "dup_x1");
        check((Integer) g.getMethod("dupX2Form1").invoke(null) == 3213, "dup_x2 form 1");
        check((Integer) g.getMethod("dupX2Form2").invoke(null) == 155, "dup_x2 form 2");
        check((Integer) g.getMethod("dup2X1Form1").invoke(null) == 32132, "dup2_x1 form 1");
        check((Integer) g.getMethod("dup2X1Form2").invoke(null) == 141, "dup2_x1 form 2");
        check((Integer) g.getMethod("dup2X2Form1").invoke(null) == 432143, "dup2_x2 form 1");
        check((Integer) g.getMethod("dup2X2Form2").invoke(null) == 1211, "dup2_x2 form 2");
        check((Integer) g.getMethod("dup2X2Form3").invoke(null) == 32132, "dup2_x2 form 3");
        check((Integer) g.getMethod("dup2X2Form4").invoke(null) == 535, "dup2_x2 form 4");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
