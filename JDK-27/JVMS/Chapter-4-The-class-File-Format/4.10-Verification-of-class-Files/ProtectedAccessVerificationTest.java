/*
 * @test
 * @summary JVMS 4.10.1.8: the protected check rejects getfield/invokevirtual
 *          of a protected superclass member in another package when the target
 *          reference is typed as the superclass instead of the current class,
 *          while access through the current class type verifies and runs; an
 *          invokespecial of a protected constructor from an unrelated class is
 *          not caught by the protected check but fails at resolution with
 *          IllegalAccessError.
 * @compile ProtectedAccessVerification.jasm
 * @run main ProtectedAccessVerificationTest
 */

import java.lang.reflect.InvocationTargetException;

public class ProtectedAccessVerificationTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void expectVerify(String cls, String msgPart) throws Exception {
        try {
            Class.forName(cls);
            check(false, cls + " was not rejected");
        } catch (VerifyError e) {
            check(e.getMessage() != null && e.getMessage().contains(msgPart),
                    cls + " message contains '" + msgPart + "', got: " + e.getMessage());
        }
    }

    public static void main(String[] args) throws Exception {
        expectVerify("pb.BadField", "Bad access to protected data in getfield");
        expectVerify("pb.BadMethod", "Bad access to protected data in invokevirtual");

        Class<?> good = Class.forName("pb.Good");
        Object g = good.getConstructor().newInstance();
        Object fieldVal = good.getMethod("goodField", good).invoke(null, g);
        check(fieldVal.equals(Integer.valueOf(0)), "protected field read returns default 0");
        Object methodVal = good.getMethod("goodMethod", good).invoke(null, g);
        check(methodVal.equals(Integer.valueOf(1)), "protected method returns 1");

        Class<?> unrelated = Class.forName("pb.Unrelated");
        try {
            unrelated.getMethod("badCtor").invoke(null);
            check(false, "protected constructor invocation was not rejected");
        } catch (InvocationTargetException ite) {
            check(ite.getCause() instanceof IllegalAccessError,
                    "protected constructor invocation -> IllegalAccessError, got " + ite.getCause());
        }

        System.out.println("PASS (" + passed + " assertions)");
    }
}
