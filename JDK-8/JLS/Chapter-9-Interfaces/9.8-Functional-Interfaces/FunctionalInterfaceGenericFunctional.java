/*
 * @test
 * @summary JLS 9.8 (Example 9.8-3): Functional<S,T> is a functional interface
 *          even though some parameterizations cannot be implemented by a single
 *          method; a parameterization with compatible return types can be
 *          implemented by a class.
 * @run main FunctionalInterfaceGenericFunctional
 */

import java.lang.FunctionalInterface;

public class FunctionalInterfaceGenericFunctional {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface I { Object m(Class c); }
    interface J<S> { S m(Class<?> c); }
    interface K<T> { T m(Class<?> c); }

    @FunctionalInterface
    interface Functional<S, T> extends I, J<S>, K<T> {}

    static class Impl implements Functional<String, String> {
        public String m(Class c) { return "x"; }
    }

    public static void main(String[] args) {
        check(Functional.class.isAnnotationPresent(FunctionalInterface.class),
              "@FunctionalInterface accepted on generic Functional<S,T>");
        Functional<String, String> f = new Impl();
        check("x".equals(f.m(String.class)), "compatible parameterization implementable by one method");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
