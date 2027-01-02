/*
 * @test
 * @summary JVMS 5.4.3.4: interface method resolution rejects a non-interface
 *          C with IncompatibleClassChangeError; falls back to a public
 *          non-static method of Object (toString/hashCode) when the interface
 *          does not declare it; throws IllegalAccessError when the selected
 *          method is a private interface method; and throws NoSuchMethodError
 *          when no method matches.
 * @compile EmptyI.java EmptyImpl.java
 * @compile InterfaceMethodResolution.jasm
 * @run main InterfaceMethodResolutionTest
 */

import java.lang.reflect.InvocationTargetException;

public class InterfaceMethodResolutionTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static Throwable cause(String cls, String method, Class<?> param, Object arg) throws Exception {
        Class<?> c = Class.forName(cls);
        try {
            c.getMethod(method, param).invoke(null, arg);
            return null;
        } catch (InvocationTargetException ite) {
            return ite.getCause();
        }
    }

    public static void main(String[] args) throws Exception {
        EmptyImpl impl = new EmptyImpl();
        Class<?> ts = Class.forName("ToStringAcc");
        check("empty-impl".equals(ts.getMethod("call", EmptyI.class).invoke(null, impl)),
                "Object.toString resolved via interface reference");
        Class<?> ha = Class.forName("HashAcc");
        check((Integer) ha.getMethod("call", EmptyI.class).invoke(null, impl) == 42,
                "Object.hashCode resolved via interface reference");

        Throwable t1 = cause("NonInterfaceAcc", "call", Object.class, new Object());
        check(t1 instanceof IncompatibleClassChangeError,
                "InterfaceMethodref with class C -> ICCE, got " + t1);

        Throwable t2 = cause("MissingIfaceMethodAcc", "call", EmptyI.class, impl);
        check(t2 instanceof NoSuchMethodError,
                "missing interface method -> NoSuchMethodError, got " + t2);

        Object priv = Class.forName("PrivImpl").newInstance();
        Class<?> pi = Class.forName("PrivIface");
        Throwable t3 = cause("PrivAcc", "call", pi, priv);
        check(t3 instanceof IllegalAccessError,
                "private interface method from outside -> IllegalAccessError, got " + t3);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
