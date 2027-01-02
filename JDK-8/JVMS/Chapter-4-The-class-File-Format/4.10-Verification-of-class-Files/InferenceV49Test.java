/*
 * @test
 * @summary JVMS 4.10.2.1/4.10.2.2: a class file of version 49.0 (no
 *          StackMapTable) must be verified by type inference.  Branches,
 *          loops, unusable merged locals and reference merges verify and run;
 *          stack depth mismatch, reference/int stack merge, unassigned local
 *          read, wrong invokestatic argument, falling off the end, long/iadd
 *          mismatch, return type mismatch, and merging to Object then
 *          returning it as String are rejected with VerifyError.
 * @compile InferenceV49.jasm
 * @run main InferenceV49Test
 */

public class InferenceV49Test {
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
        expectVerifyError("V49StackDepthMismatch");
        expectVerifyError("V49RefIntMerge");
        expectVerifyError("V49UnassignedLocal");
        expectVerifyError("V49InvokeWrongArg");
        expectVerifyError("V49FallOffEnd");
        expectVerifyError("V49LongIadd");
        expectVerifyError("V49ReturnTypeMismatch");
        expectVerifyError("V49MergeObjectToString");

        Class<?> g = Class.forName("InferenceV49Good");
        check((Integer) g.getMethod("sumTo", int.class).invoke(null, 10) == 45,
                "version 49 loop verifies and sums 0..9");
        check((Integer) g.getMethod("unusableLocal", int.class).invoke(null, 1) == 7,
                "unusable merged local is never used");
        check((Integer) g.getMethod("unusableLocal", int.class).invoke(null, 0) == 7,
                "unusable merged local other branch");
        Object o1 = g.getMethod("mergeToObject", int.class).invoke(null, 1);
        check(o1 instanceof Integer, "mergeToObject non-zero branch returns Integer");
        Object o2 = g.getMethod("mergeToObject", int.class).invoke(null, 0);
        check("hello".equals(o2), "mergeToObject zero branch returns String");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
