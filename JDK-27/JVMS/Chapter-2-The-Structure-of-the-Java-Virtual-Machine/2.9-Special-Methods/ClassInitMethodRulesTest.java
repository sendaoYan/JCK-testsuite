/*
 * @test
 * @summary JVMS 2.9.2: a method is a class initialization method only if it is
 *          named <clinit>, is void and, in a class file of version 51.0 or
 *          above, has ACC_STATIC and takes no arguments.  A version 71.0
 *          non-static or parameterized <clinit> is rejected with
 *          ClassFormatError; a version 71.0 static <clinit>()V runs on class
 *          initialization; in a version 50.0 class a non-static <clinit> is
 *          still executed; and no instruction may invoke <clinit>.
 * @compile ClassInitMethods.jasm
 * @run main ClassInitMethodRulesTest
 */

public class ClassInitMethodRulesTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static Throwable loadError(String name) {
        try {
            Class.forName(name, true, ClassInitMethodRulesTest.class.getClassLoader());
            return null;
        } catch (Throwable t) {
            return t;
        }
    }

    public static void main(String[] args) throws Exception {
        // (a) version 71.0: non-static <clinit> is rejected by format checking.
        Throwable t = loadError("ClinitNotStatic");
        check(t instanceof ClassFormatError,
                "non-static <clinit> in v71 rejected with ClassFormatError (got " + t + ")");

        // (b) version 71.0: <clinit> with parameters is rejected.
        t = loadError("ClinitWithArgs");
        check(t instanceof ClassFormatError,
                "parameterized <clinit> in v71 rejected with ClassFormatError (got " + t + ")");

        // (c) positive: static <clinit>()V runs when the class is initialized.
        Class<?> pos = Class.forName("ClinitPositive");
        check(pos.getDeclaredField("flag").getInt(null) == 1,
                "static <clinit>()V ran on Class.forName initialization");

        // (d) version 50.0: non-static void <clinit> is still the initialization
        // method and is executed.
        Class<?> v50 = Class.forName("ClinitV50NotStatic");
        check(v50.getDeclaredField("flag").getInt(null) == 1,
                "v50 non-static <clinit>()V executed on initialization");

        // (e) <clinit> cannot be invoked by a JVM instruction.
        t = loadError("ClinitInvoke");
        check(t instanceof ClassFormatError || t instanceof VerifyError,
                "invokestatic <clinit> rejected (got " + t + ")");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
