/*
 * @test
 * @summary JLS 8.8.9: the default constructor of a non-private inner member
 *          class implicitly declares one formal parameter representing the
 *          immediately enclosing instance.
 * @run main InnerClassDefaultConstructorImplicitParameter
 */
import java.lang.reflect.Constructor;

public class InnerClassDefaultConstructorImplicitParameter {
    class Inner {}
    static class StaticNested {}

    public static void main(String[] args) throws Exception {
        Constructor<?> inner = Inner.class.getDeclaredConstructors()[0];
        if (inner.getParameterCount() != 1)
            throw new AssertionError("inner default ctor parameter count: " + inner.getParameterCount());
        if (inner.getParameterTypes()[0] != InnerClassDefaultConstructorImplicitParameter.class)
            throw new AssertionError("parameter type must be the enclosing class");
        Constructor<?> nested = StaticNested.class.getDeclaredConstructors()[0];
        if (nested.getParameterCount() != 0)
            throw new AssertionError("static nested class default ctor has no implicit parameter");
        System.out.println("PASS");
    }
}
