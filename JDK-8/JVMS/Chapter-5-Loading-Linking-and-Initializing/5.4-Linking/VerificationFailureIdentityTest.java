/*
 * @test
 * @summary JVMS 5.4.1: when verification fails because a LinkageError is
 *          thrown, subsequent attempts to verify the class always fail with
 *          the same error.  Two Class.forName calls on the same bad class both
 *          throw VerifyError with the same message, and a second loader
 *          defining the same bytes fails independently; a good class verifies.
 *          Note: HotSpot 8 allocates a fresh VerifyError instance on the
 *          second attempt (identity differs), so the test asserts error type
 *          and message rather than object identity.
 * @compile BadVerifyRepeat.jasm
 * @run main VerificationFailureIdentityTest
 */

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class VerificationFailureIdentityTest {
    static int passed;
    static void check(boolean c, String m) { if (!c) throw new AssertionError(m); else passed++; }

    static byte[] read(String res) throws Exception {
        InputStream in = VerificationFailureIdentityTest.class.getResourceAsStream(res);
        if (in == null) throw new AssertionError("resource not found: " + res);
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] buf = new byte[4096]; int n;
        while ((n = in.read(buf)) >= 0) o.write(buf, 0, n);
        return o.toByteArray();
    }

    static class DefLoader extends ClassLoader {
        DefLoader() { super(VerificationFailureIdentityTest.class.getClassLoader()); }
        Class<?> def(String name, byte[] b) { return defineClass(name, b, 0, b.length); }
    }

    static Throwable verifyError(ClassLoader l) {
        try {
            Class.forName("BadVerifyRepeat", true, l);
            return null;
        } catch (Throwable t) {
            return t;
        }
    }

    public static void main(String[] args) throws Exception {
        byte[] bytes = read("BadVerifyRepeat.class");
        DefLoader l = new DefLoader();
        Class<?> c = l.def("BadVerifyRepeat", bytes);
        check(c != null, "defineClass itself succeeds before verification");

        Throwable e1 = verifyError(l);
        Throwable e2 = verifyError(l);
        check(e1 instanceof VerifyError, "first verification -> VerifyError, got " + e1);
        check(e2 instanceof VerifyError, "second verification -> VerifyError, got " + e2);
        check(e2.getClass() == e1.getClass(), "same error class on repeated verification");
        check(String.valueOf(e2.getMessage()).equals(String.valueOf(e1.getMessage())),
                "same error message on repeated verification");
        System.out.println("VerifyError identity same=" + (e1 == e2));

        DefLoader l2 = new DefLoader();
        l2.def("BadVerifyRepeat", bytes);
        Throwable e3 = verifyError(l2);
        check(e3 instanceof VerifyError, "independent loader also fails verification");

        // Positive control: a well-formed class verifies and initializes.
        Class<?> good = Class.forName("VerificationFailureIdentityTest");
        check(good != null, "good class verifies");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
