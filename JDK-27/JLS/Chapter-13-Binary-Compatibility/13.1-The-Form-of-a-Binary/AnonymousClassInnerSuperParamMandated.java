/*
 * @test
 * @summary JLS 13.1: the first formal parameter of an anonymous constructor of an
 *          anonymous class whose superclass is an inner class (not in a static
 *          context) is declared implicitly in source code and must be marked as
 *          mandated (reflected as Parameter.isImplicit()).
 * @run main AnonymousClassInnerSuperParamMandated
 */

import java.lang.reflect.Constructor;
import java.lang.reflect.Parameter;
public class AnonymousClassInnerSuperParamMandated {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        AnonymousClassInnerSuperParamMandated outer = new AnonymousClassInnerSuperParamMandated();
        Object anon = outer.make();
        Constructor<?> ctor = anon.getClass().getDeclaredConstructors()[0];
        check(ctor.getParameterCount() == 1,
                "anonymous constructor has one implicit formal parameter: " + ctor);
        Parameter p = ctor.getParameters()[0];
        check(p.isImplicit(), "first parameter is mandated/implicit: " + p);
        System.out.println("PASS (" + passed + " assertions)");
    }

    class Inner { }

    Object make() {
        return new Inner() { };
    }
}
