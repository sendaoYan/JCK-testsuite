/*
 * @test
 * @summary JLS 15.9.5/15.9.5.1: an anonymous class declared by a class
 *          instance creation expression is never final, abstract, or sealed,
 *          is always an inner class, and is not a member of any class; the
 *          first formal parameter of its anonymous constructor is the
 *          immediately enclosing instance when the superclass is an inner
 *          class; evaluating a qualified class instance creation with a null
 *          Primary throws NullPointerException.
 * @run main AnonymousClassProperties
 */

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

public class AnonymousClassProperties {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    class Inner { }

    Object makeInInstanceMethod() {
        return new Inner() { };
    }

    public static void main(String[] args) throws Exception {
        Object o = new Object() { };
        Class<?> c = o.getClass();
        int mods = c.getModifiers();
        check(c.isAnonymousClass(), "is an anonymous class");
        check(!Modifier.isFinal(mods), "anonymous class is never final");
        check(!Modifier.isAbstract(mods), "anonymous class is never abstract");
        check(!c.isSealed(), "anonymous class is never sealed");
        check(!Modifier.isStatic(mods), "anonymous class is not static (inner class)");
        check(!c.isMemberClass(), "anonymous class is not a member class");
        check(c.getDeclaringClass() == null, "not a member: getDeclaringClass is null");
        check(c.getEnclosingClass() != null, "has an enclosing class");

        AnonymousClassProperties outer = new AnonymousClassProperties();
        Object anon = outer.new Inner() { };
        Constructor<?> ctor = anon.getClass().getDeclaredConstructors()[0];
        Class<?>[] params = ctor.getParameterTypes();
        check(params.length == 1 && params[0] == AnonymousClassProperties.class,
                "anonymous constructor first parameter is the enclosing instance");

        boolean npe = false;
        try {
            ((AnonymousClassProperties) null).new Inner();
        } catch (NullPointerException e) {
            npe = true;
        }
        check(npe, "null Primary in qualified creation throws NPE");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
