/*
 * @test
 * @summary JLS 8.8.1 (Java SE 8): the constructor of a non-private inner member
 *          class implicitly declares, as the first formal parameter, a variable
 *          representing the immediately enclosing instance of the class.
 * @run main InnerClassConstructorEnclosingParameter
 */

import java.lang.reflect.Constructor;

public class InnerClassConstructorEnclosingParameter {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class Outer {
        class Inner {}
    }

    public static void main(String[] args) {
        Constructor<?>[] ctors = Outer.Inner.class.getDeclaredConstructors();
        check(ctors.length == 1, "single implicitly declared default constructor");
        Class<?>[] params = ctors[0].getParameterTypes();
        check(params.length == 1, "constructor implicitly declares one formal parameter");
        check(params[0] == Outer.class, "first parameter is the immediately enclosing class Outer");
        Outer o = new Outer();
        Outer.Inner in = o.new Inner();
        check(in.getClass() == Outer.Inner.class, "inner class instance created with enclosing instance");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
