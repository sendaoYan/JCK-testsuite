/*
 * @test
 * @summary JVMS 5.4.3: an unresolved symbolic reference that fails resolution
 *          fails at the point of use, and every subsequent resolution of the
 *          same reference fails with the same error type and message.  Field
 *          and method references whose static/non-static kind does not match
 *          the instruction throw IncompatibleClassChangeError; missing
 *          members throw NoSuchFieldError / NoSuchMethodError.  (Resolution of
 *          each invokedynamic call site is cached separately and verified in
 *          BootstrapMethodResolutionTest.)
 * @compile ResolutionFailureCache.jasm
 * @run main ResolutionFailureCacheTest
 */

import java.lang.reflect.InvocationTargetException;

public class ResolutionFailureCacheTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static Throwable invokeError(Class<?> c, String method) throws Exception {
        try {
            c.getMethod(method).invoke(null);
            return null;
        } catch (InvocationTargetException ite) {
            return ite.getCause();
        }
    }

    static void expectSameError(Class<?> c, String method, Class<?> expected) throws Exception {
        Throwable t1 = invokeError(c, method);
        Throwable t2 = invokeError(c, method);
        check(expected.isInstance(t1), method + " first attempt -> " + expected.getSimpleName()
                + ", got " + t1);
        check(expected.isInstance(t2), method + " second attempt -> " + expected.getSimpleName()
                + ", got " + t2);
        check(t1.getMessage() != null && t1.getMessage().equals(t2.getMessage()),
                method + " repeated resolution reports the same message: '"
                        + (t1 == null ? null : t1.getMessage()) + "' vs '"
                        + (t2 == null ? null : t2.getMessage()) + "'");
    }

    public static void main(String[] args) throws Exception {
        Class<?> c = Class.forName("Mismatch");
        expectSameError(c, "getfieldStatic", IncompatibleClassChangeError.class);
        expectSameError(c, "putfieldStatic", IncompatibleClassChangeError.class);
        expectSameError(c, "getstaticInstance", IncompatibleClassChangeError.class);
        expectSameError(c, "putstaticInstance", IncompatibleClassChangeError.class);
        expectSameError(c, "invokevirtualStatic", IncompatibleClassChangeError.class);
        expectSameError(c, "invokestaticInstance", IncompatibleClassChangeError.class);
        expectSameError(c, "missingField", NoSuchFieldError.class);
        expectSameError(c, "missingMethod", NoSuchMethodError.class);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
