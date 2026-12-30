/*
 * @test
 * @summary JLS 9.1.1.1 (Java SE 8): every interface is implicitly abstract; the
 *          abstract modifier is obsolete and may be redundantly specified.
 * @run main InterfaceImplicitlyAbstract
 */

import java.lang.reflect.Modifier;

public class InterfaceImplicitlyAbstract {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface Implicit { void m(); }
    abstract interface Explicit { void m(); }

    public static void main(String[] args) {
        check(Modifier.isAbstract(Implicit.class.getModifiers()), "interface is implicitly abstract");
        check(Modifier.isInterface(Implicit.class.getModifiers()), "interface modifier set");
        check(Modifier.isAbstract(Explicit.class.getModifiers()), "redundant abstract modifier is accepted");
        check(Modifier.isInterface(Explicit.class.getModifiers()), "explicitly abstract interface is still an interface");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
