/*
 * @test
 * @summary JLS 12.4.1: a static method declared by T is invoked through the name
 *          of a subclass initializes only the class that actually declares the
 *          method; the subclass is not initialized.
 * @run main StaticMethodViaSubclassName
 */

public class StaticMethodViaSubclassName {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final StringBuilder log = new StringBuilder();

    static class Super {
        static {
            log.append("Super ");
        }

        static void m() {
            log.append("m ");
        }
    }

    static class Sub extends Super {
        static {
            log.append("Sub ");
        }
    }

    public static void main(String[] args) {
        Sub.m();
        check("Super m ".equals(log.toString()),
              "only the declaring class Super is initialized: " + log);
        System.out.println("PASS (" + passed + " assertions)");
    }
}
