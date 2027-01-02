/*
 * @test
 * @summary JLS 11.2.3 (Java SE 8, note): no compile-time error is due if an
 *          instance initializer of an anonymous class can throw a checked
 *          exception; the compiler generates a suitable throws clause.
 * @run main AnonymousClassInitializerThrowsChecked
 */

import java.io.IOException;
import java.lang.reflect.Constructor;

public class AnonymousClassInitializerThrowsChecked {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static Runnable make() throws IOException {
        // The anonymous class instance initializer can throw a checked exception.
        Runnable r = new Runnable() {
            {
                if (System.nanoTime() < 0) throw new IOException("from initializer");
            }
            public void run() {}
        };
        return r;
    }

    public static void main(String[] args) throws IOException {
        Runnable r = make();
        check(r != null, "anonymous class with throwing initializer compiles and runs");
        r.run();
        // The compiler-generated constructor must declare the checked exception
        // thrown by the instance initializer in its throws clause.
        boolean declaresIOException = false;
        for (Constructor<?> c : r.getClass().getDeclaredConstructors()) {
            for (Class<?> t : c.getExceptionTypes()) {
                if (t == IOException.class) declaresIOException = true;
            }
        }
        check(declaresIOException, "generated anonymous class constructor declares IOException");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
