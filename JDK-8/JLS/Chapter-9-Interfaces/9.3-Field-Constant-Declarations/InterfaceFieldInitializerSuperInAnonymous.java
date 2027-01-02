/*
 * @test
 * @summary JLS 9.3.1 (Java SE 8): the keyword super is permitted in the
 *          initializer of an interface field when it occurs within the body of
 *          an anonymous class.
 * @run main InterfaceFieldInitializerSuperInAnonymous
 */

import java.util.concurrent.Callable;

public class InterfaceFieldInitializerSuperInAnonymous {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface I {
        Callable<Integer> c = new Callable<Integer>() {
            public Integer call() {
                return super.hashCode();   // refers to Object.hashCode, inside anonymous class body
            }
        };
    }

    public static void main(String[] args) throws Exception {
        check(I.c != null, "field initialized with anonymous class");
        Integer h = I.c.call();
        check(h == System.identityHashCode(I.c), "super.hashCode() in anonymous class body returns identity hash");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
