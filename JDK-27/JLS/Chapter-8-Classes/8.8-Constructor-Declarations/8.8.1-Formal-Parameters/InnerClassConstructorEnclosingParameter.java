/*
 * @test
 * @summary JLS 8.8.1: the constructor of a non-private inner member class
 *          implicitly declares, as the first formal parameter, a variable
 *          representing the immediately enclosing instance of the class.
 * @run main InnerClassConstructorEnclosingParameter
 */
import java.lang.reflect.Constructor;

class Outer {
    class Inner {
        Inner() {}
        Inner(int x) {}
    }
}

public class InnerClassConstructorEnclosingParameter {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) throws Exception {
        Constructor<?>[] ctors = Outer.Inner.class.getDeclaredConstructors();
        check(ctors.length == 2, "two declared constructors");
        for (Constructor<?> c : ctors) {
            Class<?>[] params = c.getParameterTypes();
            if (params.length == 1) {
                check(params[0] == Outer.class,
                      "implicit default constructor's sole parameter is the enclosing instance: "
                      + params[0]);
            } else if (params.length == 2) {
                check(params[0] == Outer.class,
                      "first parameter is the enclosing instance: " + params[0]);
                check(params[1] == int.class, "second parameter is int: " + params[1]);
            } else {
                throw new AssertionError("unexpected parameter count: " + params.length);
            }
        }
        System.out.println("PASS (" + passed + " assertions)");
    }
}
