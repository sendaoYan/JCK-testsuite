/*
 * @test
 * @summary JLS 15.9.2: an anonymous subclass of a static nested class may be
 *          created in a static context because a static nested class needs no
 *          immediately enclosing instance; and a qualified creation
 *          o.new Inner() { } of an inner class takes the enclosing instance
 *          as the first anonymous constructor parameter.
 * @run main AnonymousInStaticContext
 */

import java.lang.reflect.Constructor;

public class AnonymousInStaticContext {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class StaticNested { }

    class Inner { }

    static Object makeInStatic() {
        return new StaticNested() { };
    }

    public static void main(String[] args) throws Exception {
        Object o = makeInStatic();
        check(o instanceof StaticNested && o.getClass().isAnonymousClass(),
                "anonymous subclass of static nested class in static context");

        AnonymousInStaticContext outer = new AnonymousInStaticContext();
        Object anon = outer.new Inner() { };
        Constructor<?> ctor = anon.getClass().getDeclaredConstructors()[0];
        Class<?>[] params = ctor.getParameterTypes();
        check(params.length == 1 && params[0] == AnonymousInStaticContext.class,
                "o.new Inner(){} anonymous constructor parameter is [Outer]");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
