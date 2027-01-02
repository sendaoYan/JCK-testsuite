/*
 * @test
 * @summary JVMS 4.6/4.7.3: an abstract or native method must not have a Code attribute (4.7.3); one that does is rejected with ClassFormatError
 * @compile AbstractMethodWithCode.jasm
 * @run main AbstractMethodWithCodeTest
 */

public class AbstractMethodWithCodeTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    public static void main(String[] args) throws Exception {
        Throwable t = null;
        try {
            Class.forName("AbstractMethodWithCode");
        } catch (Throwable x) {
            t = x;
        }
        check(t instanceof ClassFormatError, "AbstractMethodWithCode rejected with ClassFormatError: " + t);
        if (t != null) System.out.println("rejected with: " + t);
        System.out.println("PASS (" + passed + " assertions)");
    }
}
