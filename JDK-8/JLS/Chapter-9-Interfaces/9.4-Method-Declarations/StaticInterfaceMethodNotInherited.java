/*
 * @test
 * @summary JLS 9.4 (Java SE 8): a static interface method is not inherited by a class
 *          that implements the interface; it is invoked only through the interface.
 * @run main StaticInterfaceMethodNotInherited
 */
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

public class StaticInterfaceMethodNotInherited {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface I {
        static int m() { return 42; }
    }
    static class Impl implements I {}

    public static void main(String[] args) throws Exception {
        check(I.m() == 42, "static method called through the interface");
        Method im = I.class.getDeclaredMethod("m");
        check(Modifier.isStatic(im.getModifiers()), "interface method is static");
        try {
            Impl.class.getMethod("m");
            throw new AssertionError("static interface method must not be inherited by implementing class");
        } catch (NoSuchMethodException expected) {
            // expected: Impl does not inherit I.m()
        }
        System.out.println("PASS (" + passed + " assertions)");
    }
}
