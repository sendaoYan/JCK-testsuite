/*
 * @test
 * @summary JVMS 4.10.1.9 "multianewarray": the CP entry must be an array type
 *          with dimension >= Dim, Dim must be strictly positive, and Dim int
 *          values must be on the stack.  Each violation yields VerifyError; a
 *          valid [[I allocation with Dim 2 executes.
 * @compile MultiANewArrayVerifyRules.jasm
 * @run main MultiANewArrayVerifyRulesTest
 */

public class MultiANewArrayVerifyRulesTest {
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
        expectVerifyError("MultiDimExceeds");
        expectVerifyError("MultiDimZero");
        expectVerifyError("MultiStackUnderflow");
        expectVerifyError("MultiNonArrayType");

        Class<?> g = Class.forName("MultiGood");
        int[][] a = (int[][]) g.getMethod("make", int.class, int.class)
                .invoke(null, 2, 3);
        check(a.length == 2 && a[0].length == 3, "multianewarray [[I dim 2 allocates 2x3");
        check((Integer) g.getMethod("lengthOf", int.class, int.class)
                .invoke(null, 4, 5) == 4, "arraylength after multianewarray");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
