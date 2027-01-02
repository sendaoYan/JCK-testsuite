/*
 * @test
 * @summary JVMS 4.6: a method must not have both the ACC_ABSTRACT and
 *          ACC_NATIVE flags set; such a method_info is rejected with
 *          ClassFormatError when the class is derived.
 * @compile AbstractNativeMethod.jasm
 * @run main AbstractNativeMethodTest
 */

public class AbstractNativeMethodTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    public static void main(String[] args) throws Exception {
        Throwable t = null;
        try {
            Class.forName("AbstractNativeMethod");
        } catch (Throwable x) {
            t = x;
        }
        check(t instanceof ClassFormatError,
                "abstract native method rejected with ClassFormatError: " + t);
        if (t != null) System.out.println("rejected with: " + t);
        System.out.println("PASS (" + passed + " assertions)");
    }
}
