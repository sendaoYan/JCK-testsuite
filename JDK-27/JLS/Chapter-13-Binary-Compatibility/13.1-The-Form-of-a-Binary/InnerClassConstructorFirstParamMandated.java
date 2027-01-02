/*
 * @test
 * @summary JLS 13.1: the first formal parameter of a constructor of a non-private inner
 *          member class is declared implicitly in source code and must be marked
 *          as mandated (reflected as Parameter.isImplicit()).
 * @run main InnerClassConstructorFirstParamMandated
 */

import java.lang.reflect.Constructor;
import java.lang.reflect.Parameter;
public class InnerClassConstructorFirstParamMandated {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        Constructor<?> ctor = Inner.class.getDeclaredConstructors()[0];
        check(ctor.getParameterCount() == 1,
                "inner class constructor has one implicit formal parameter: " + ctor);
        Parameter p = ctor.getParameters()[0];
        check(p.isImplicit(), "first parameter is mandated/implicit: " + p);
        check(Inner.class.getName().equals("InnerClassConstructorFirstParamMandated$Inner"),
                "inner class binary name: " + Inner.class.getName());
        System.out.println("PASS (" + passed + " assertions)");
    }

    class Inner { }
}
