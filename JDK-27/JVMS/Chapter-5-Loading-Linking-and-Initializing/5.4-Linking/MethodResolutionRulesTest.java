/*
 * @test
 * @summary JVMS 5.4.3.3 / 5.4.6: invokevirtual Methodref naming an interface
 *          fails resolution with IncompatibleClassChangeError; a class method
 *          reference to a default method resolves to the maximally-specific
 *          superinterface default method and executes it; two non-abstract
 *          maximally-specific candidates cause IncompatibleClassChangeError;
 *          a class declaration overrides the default; a missing method fails
 *          with NoSuchMethodError.
 * @compile MethodResolutionRules.jasm
 * @run main MethodResolutionRulesTest
 */

import java.lang.reflect.InvocationTargetException;

public class MethodResolutionRulesTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static Object call(String cls, String method, Class<?> paramType, Object arg) throws Exception {
        Class<?> c = Class.forName(cls);
        try {
            return c.getMethod(method, paramType).invoke(null, arg);
        } catch (InvocationTargetException ite) {
            throw new AssertionError(cls + "." + method + " threw " + ite.getCause(), ite.getCause());
        }
    }

    static Throwable callError(String cls, String method, Class<?> paramType, Object arg)
            throws Exception {
        Class<?> c = Class.forName(cls);
        try {
            c.getMethod(method, paramType).invoke(null, arg);
            return null;
        } catch (InvocationTargetException ite) {
            return ite.getCause();
        }
    }

    public static void main(String[] args) throws Exception {
        Class<?> c1 = Class.forName("C1");
        Object o1 = c1.getConstructor().newInstance();
        check(call("C1", "call", c1, o1).equals(5),
                "invokevirtual C1.m resolves to default Ifc.m returning 5");

        Class<?> c4 = Class.forName("C4");
        Object o4 = c4.getConstructor().newInstance();
        check(call("C4", "call", c4, o4).equals(9),
                "class-declared C4.m overrides the default and returns 9");

        Class<?> c2 = Class.forName("C2");
        Object o2 = c2.getConstructor().newInstance();
        Throwable t1 = callError("C2", "call", c2, o2);
        check(t1 instanceof IncompatibleClassChangeError,
                "two conflicting default methods -> ICCE, got " + t1);

        Class<?> ifc = Class.forName("Ifc");
        Throwable t2 = callError("BadVirtualOnInterface", "call", ifc, null);
        check(t2 instanceof IncompatibleClassChangeError,
                "invokevirtual Methodref naming an interface -> ICCE, got " + t2);

        Class<?> c5 = Class.forName("C5");
        Object o5 = c5.getConstructor().newInstance();
        Throwable t3 = callError("C5", "call", c5, o5);
        check(t3 instanceof NoSuchMethodError,
                "missing method -> NoSuchMethodError, got " + t3);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
