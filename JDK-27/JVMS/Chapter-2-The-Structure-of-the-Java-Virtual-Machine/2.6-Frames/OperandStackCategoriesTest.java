/*
 * @test
 * @summary JVMS 2.6.2: a long/double contributes two units to the operand-stack
 *          depth, and stack-manipulation instructions cannot modify or break up
 *          individual values: swap on a long, pop of half a long and dup of
 *          half a long are rejected with VerifyError, while pop2 of a long,
 *          pop2 of two ints and dup2 of a long are valid.
 * @compile OperandStackCategories.jasm
 * @run main OperandStackCategoriesTest
 */

public class OperandStackCategoriesTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static Throwable loadError(String name) {
        try {
            Class.forName(name, true, OperandStackCategoriesTest.class.getClassLoader());
            return null;
        } catch (Throwable t) {
            return t;
        }
    }

    public static void main(String[] args) throws Exception {
        // Negative: category-2 values cannot be split by swap, pop or dup.
        for (String name : new String[]{"StackSwapLong", "StackPopLong", "StackDupLong"}) {
            Throwable t = loadError(name);
            check(t instanceof VerifyError,
                    name + " rejected with VerifyError (got " + t + ")");
        }

        // Positive: pop2 discards a long or two ints; dup2 duplicates a long.
        Class<?> pop2Long = Class.forName("StackPop2Long");
        check(pop2Long.getMethod("ok").invoke(null).equals(3),
                "pop2 discards a category-2 value");
        Class<?> pop2Ints = Class.forName("StackPop2TwoInts");
        check(pop2Ints.getMethod("ok").invoke(null).equals(4),
                "pop2 discards two category-1 values");
        Class<?> dup2Long = Class.forName("StackDup2Long");
        check(dup2Long.getMethod("ok").invoke(null).equals(2L),
                "dup2 duplicates a category-2 value");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
