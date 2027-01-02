/*
 * @test
 * @summary JLS 15.12.3 (Java SE 8): a non-abstract super.m() invokes the
 *          superclass implementation, and a default method of a direct
 *          superinterface is invoked with the form I.super.m().  (A bare
 *          super.m() searches only the superclass, so it does not reach an
 *          interface default method.)
 * @run main InterfaceDefaultSuperInvocation
 */

public class InterfaceDefaultSuperInvocation {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class A {
        String m() { return "A"; }
    }

    static class B extends A {
        String m() { return "B"; }
        String viaSuper() { return super.m(); }
    }

    interface I {
        default String m() { return "I"; }
    }

    static class C implements I {
        public String m() { return "C"; }
        String viaIfaceSuper() { return I.super.m(); }
    }

    public static void main(String[] args) {
        check("A".equals(new B().viaSuper()), "super.m() invokes the superclass method");
        check("I".equals(new C().viaIfaceSuper()), "I.super.m() invokes the default method");
        check("C".equals(new C().m()), "plain invocation uses the overriding method");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
