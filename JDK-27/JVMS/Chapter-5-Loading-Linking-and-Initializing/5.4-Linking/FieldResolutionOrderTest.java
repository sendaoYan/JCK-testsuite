/*
 * @test
 * @summary JVMS 5.4.3.2: field resolution searches the class C, then direct
 *          superinterfaces recursively, then the superclass recursively.  A
 *          field present in both a superinterface and the superclass resolves
 *          to the superinterface's field (and initializes that interface); a
 *          field only in the superclass resolves there; a missing field
 *          throws NoSuchFieldError on every resolution attempt.
 * @compile FieldResolutionOrder.jasm
 * @run main FieldResolutionOrderTest
 */

import java.lang.reflect.InvocationTargetException;

public class FieldResolutionOrderTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static Object call(Class<?> c, String m) throws Exception {
        try {
            return c.getMethod(m).invoke(null);
        } catch (InvocationTargetException ite) {
            throw new AssertionError(m + " threw " + ite.getCause(), ite.getCause());
        }
    }

    public static void main(String[] args) throws Exception {
        Class<?> d = Class.forName("D");
        Object v = call(d, "get");
        check(v.equals(2), "getstatic D.f resolves to superinterface I.f == 2, got " + v);
        check(call(d, "pInit").equals(1), "superclass P initialized as part of D init");
        check(call(d, "iInit").equals(1), "interface I initialized by field resolution");

        Class<?> e = Class.forName("E");
        check(call(e, "get").equals(1), "getstatic E.f resolves to superclass P.f == 1");

        Class<?> nf = Class.forName("NoField");
        java.lang.reflect.Method get = nf.getMethod("get");
        for (int i = 0; i < 2; i++) {
            try {
                get.invoke(null);
                check(false, "missing field resolution succeeded on attempt " + i);
            } catch (InvocationTargetException ite) {
                check(ite.getCause() instanceof NoSuchFieldError,
                        "attempt " + i + " throws NoSuchFieldError, got " + ite.getCause());
            }
        }

        System.out.println("PASS (" + passed + " assertions)");
    }
}
