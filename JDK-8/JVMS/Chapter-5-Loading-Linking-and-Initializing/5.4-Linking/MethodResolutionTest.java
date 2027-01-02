/*
 * @test
 * @summary JVMS 5.4.3.3: method resolution throws IncompatibleClassChangeError
 *          when the referenced class is an interface; chooses the maximally-
 *          specific non-abstract superinterface method (DefB.m returns 2 over
 *          DefA.m returning 1); throws IllegalAccessError for an inaccessible
 *          class/method; and throws NoSuchMethodError for a missing method.
 * @compile DefA.java DefB.java DefC.java
 * @compile pkg/HiddenClass.java pkg/VisibleClass.java
 * @compile MethodResolutionAccessors.jasm
 * @run main MethodResolutionTest
 */

import java.lang.reflect.InvocationTargetException;

public class MethodResolutionTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void expectCause(String cls, String method, Class<?> param, Object arg, Class<?> err)
            throws Exception {
        Class<?> c = Class.forName(cls);
        try {
            if (param == null) c.getMethod(method).invoke(null);
            else c.getMethod(method, param).invoke(null, arg);
            throw new AssertionError(cls + "." + method + ": no " + err.getName());
        } catch (InvocationTargetException ite) {
            check(err.isInstance(ite.getCause()),
                    cls + "." + method + " -> " + err.getName() + ", got " + ite.getCause());
        }
    }

    public static void main(String[] args) throws Exception {
        expectCause("InvokeStaticOnInterface", "call", null, null,
                IncompatibleClassChangeError.class);
        expectCause("InvokeVirtualOnInterface", "call", Runnable.class,
                new Runnable() { public void run() { } },
                IncompatibleClassChangeError.class);
        try {
            Class<?> c = Class.forName("InvokeSpecialOnInterface");
            c.getDeclaredConstructor().newInstance();
            c.getMethod("call").invoke(c.getDeclaredConstructor().newInstance());
            throw new AssertionError("invokespecial on interface did not throw ICCE");
        } catch (InvocationTargetException ite) {
            check(ite.getCause() instanceof IncompatibleClassChangeError,
                    "invokespecial on interface -> ICCE, got " + ite.getCause());
        }

        Class<?> acc = Class.forName("MethodResolutionAccessor");
        DefC inst = new DefC();
        check((Integer) acc.getMethod("callC", DefC.class).invoke(null, inst) == 2,
                "Methodref DefC.m resolves to maximally-specific DefB.m (2)");
        check((Integer) acc.getMethod("callB", DefB.class).invoke(null, inst) == 2,
                "InterfaceMethodref DefB.m returns 2");
        check((Integer) acc.getMethod("callA", DefA.class).invoke(null, inst) == 2,
                "InterfaceMethodref DefA.m dispatches to DefB.m (2)");

        expectCause("MethodResolutionAccessor", "hiddenClass", null, null,
                IllegalAccessError.class);
        expectCause("MethodResolutionAccessor", "hiddenMethod", null, null,
                IllegalAccessError.class);
        expectCause("MethodResolutionAccessor", "missing", null, null,
                NoSuchMethodError.class);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
