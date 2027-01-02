/*
 * @test
 * @summary JVMS 2.9.1: an instance initialization method must be defined in a
 *          class, be named <init> and be void.  A non-void <init>, an
 *          interface <init>, and an <init> carrying ACC_STATIC, ACC_FINAL,
 *          ACC_SYNCHRONIZED or ACC_NATIVE are rejected with ClassFormatError;
 *          invokestatic and invokevirtual targeting <init> are rejected by
 *          verification.
 * @compile InstanceInitMethods.jasm
 * @run main InstanceInitMethodRulesTest
 */

public class InstanceInitMethodRulesTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static Throwable loadError(String name) {
        try {
            Class.forName(name, true, InstanceInitMethodRulesTest.class.getClassLoader());
            return null;
        } catch (Throwable t) {
            return t;
        }
    }

    public static void main(String[] args) throws Exception {
        // (a) non-void <init> is not an instance initialization method.
        Throwable t = loadError("InitNonVoid");
        check(t instanceof ClassFormatError,
                "non-void <init> rejected with ClassFormatError (got " + t + ")");

        // (b) an interface cannot declare <init>.
        t = loadError("InitInInterface");
        check(t instanceof ClassFormatError,
                "interface <init> rejected with ClassFormatError (got " + t + ")");

        // (c) <init> may only be invoked by invokespecial on an uninitialized
        // instance; invokestatic and invokevirtual are rejected.
        t = loadError("InitInvokestatic");
        check(t instanceof VerifyError,
                "invokestatic <init> rejected with VerifyError (got " + t + ")");
        t = loadError("InitInvokevirtual");
        check(t instanceof VerifyError,
                "invokevirtual <init> rejected with VerifyError (got " + t + ")");

        // (d) ACC_STATIC/ACC_FINAL/ACC_SYNCHRONIZED/ACC_NATIVE on <init> are illegal.
        for (String name : new String[]{"InitStatic", "InitFinal",
                                        "InitSynchronized", "InitNative"}) {
            t = loadError(name);
            check(t instanceof ClassFormatError,
                    name + " <init> rejected with ClassFormatError (got " + t + ")");
        }

        System.out.println("PASS (" + passed + " assertions)");
    }
}
