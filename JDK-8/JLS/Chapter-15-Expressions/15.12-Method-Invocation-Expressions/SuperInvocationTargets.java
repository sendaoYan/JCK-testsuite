/*
 * @test
 * @summary JLS 15.12.1 (Java SE 8): unqualified super.m() invokes the
 *          superclass implementation, and a direct-superinterface-qualified
 *          Superinterface.super.m() invokes the superinterface's default
 *          method (including from an anonymous inner class for a lexically
 *          enclosing class).
 * @run main SuperInvocationTargets
 */

public class SuperInvocationTargets {
    static int passed;
    static String subResult;
    static String ifaceResult;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class Superclass {
        String foo() { return "Superclass"; }
    }

    static class Subclass1 extends Superclass {
        String foo() { throw new UnsupportedOperationException(); }
        Runnable tweak = new Runnable() {
            public void run() {
                subResult = Subclass1.super.foo();   // gets the Superclass behavior
            }
        };
    }

    interface Superinterface {
        default String foo() { return "Superinterface"; }
    }

    static class Subclass2 implements Superinterface {
        public String foo() { throw new UnsupportedOperationException(); }
        void tweak() {
            ifaceResult = Superinterface.super.foo();   // gets the default behavior
        }
    }

    static class Plain extends Superclass {
        String foo() { return "Plain"; }
        String callSuper() { return super.foo(); }
    }

    public static void main(String[] args) {
        new Subclass1().tweak.run();
        check("Superclass".equals(subResult), "Subclass1.super.foo() invokes Superclass.foo()");
        Subclass2 s2 = new Subclass2();
        s2.tweak();
        check("Superinterface".equals(ifaceResult), "Superinterface.super.foo() invokes the default method");
        check("Superclass".equals(new Plain().callSuper()), "super.foo() invokes the superclass method");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
