/*
 * @test
 * @summary JVMS 2.9/4.6 (Java SE 8): a class or interface initialization
 *          method must be named <clinit>, take no arguments and be void; a
 *          static <clinit>(I)V is accepted but is not an initialization method
 *          and is never invoked.  Two <clinit>()V methods violate the
 *          uniqueness of name and descriptor (ClassFormatError), and an
 *          instance initialization method may be invoked only by invokespecial
 *          (invokestatic on <init> is a VerifyError).
 * @compile SpecialMethodsVariantsHolder.java SpecialMethodsClinitArgs.jasm SpecialMethodsDuplicateClinit.jasm SpecialMethodsInitStaticInvoke.jasm
 * @run main SpecialMethodsClinitVariantsTest
 */

public class SpecialMethodsClinitVariantsTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        // Static <clinit>(I)V is accepted; it has arguments so it is not the
        // initialization method and never runs during initialization.
        Class.forName("SpecialMethodsClinitArgs");
        check(SpecialMethodsVariantsHolder.argsClinitValue == 0,
                "static <clinit>(I)V is never invoked by the JVM");
        new SpecialMethodsClinitArgs();
        check(SpecialMethodsVariantsHolder.argsClinitValue == 0,
                "static <clinit>(I)V still not invoked after instantiation");

        // Two <clinit>()V methods: duplicate name and descriptor.
        boolean duplicateRejected = false;
        try {
            Class.forName("SpecialMethodsDuplicateClinit");
        } catch (ClassFormatError expected) {
            duplicateRejected = true;
        }
        check(duplicateRejected, "duplicate <clinit>()V rejected with ClassFormatError");
        check(SpecialMethodsVariantsHolder.duplicateClinitValue == 0,
                "neither duplicate <clinit> ran");

        // invokestatic on <init> is rejected at verification.
        boolean staticInitRejected = false;
        try {
            Class.forName("SpecialMethodsInitStaticInvoke");
        } catch (VerifyError expected) {
            staticInitRejected = true;
        }
        check(staticInitRejected, "invokestatic on <init> rejected with VerifyError");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
