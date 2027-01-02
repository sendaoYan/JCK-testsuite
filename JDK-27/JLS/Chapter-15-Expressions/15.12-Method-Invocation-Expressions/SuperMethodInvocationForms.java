/*
 * @test
 * @summary JLS 15.12.1: the TypeName.super form invokes the superclass
 *          method of a lexically enclosing class (Subclass1.super.foo() in an
 *          anonymous class), and InterfaceName.super invokes the default
 *          method of a direct superinterface (Superinterface.super.foo()).
 * @run main SuperMethodInvocationForms
 */

public class SuperMethodInvocationForms {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class Superclass {
        String value;
        void foo() { value = "Hi"; }
    }

    static class Subclass1 extends Superclass {
        public void foo() { throw new UnsupportedOperationException(); }
        Runnable tweak = new Runnable() {
            public void run() {
                Subclass1.super.foo();
            }
        };
    }

    interface Superinterface {
        String[] holder = { "" };
        default void foo() { holder[0] = "Hi"; }
    }

    static class Subclass2 implements Superinterface {
        public void foo() { throw new UnsupportedOperationException(); }
        void tweak() {
            Superinterface.super.foo();
        }
    }

    public static void main(String[] args) {
        Subclass1 s1 = new Subclass1();
        s1.tweak.run();
        check("Hi".equals(s1.value), "Subclass1.super.foo() invokes superclass method");

        Superinterface.holder[0] = "";
        Subclass2 s2 = new Subclass2();
        s2.tweak();
        check("Hi".equals(Superinterface.holder[0]),
                "Superinterface.super.foo() invokes default method");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
