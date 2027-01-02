/*
 * @test
 * @summary JLS 12.4.2 (Java SE 8, step 7): when a class is initialized, its superclass
 *          is initialized first, then all superinterfaces that declare at least one
 *          default method, enumerated recursively over the superinterface hierarchy
 *          (superinterfaces before the interface, left to right); superinterfaces
 *          that declare no default method are not initialized.
 * @run main SuperinterfaceInitializationOrder
 */

public class SuperinterfaceInitializationOrder {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }


    static final StringBuilder log = new StringBuilder();

    static int log(String s) {
        log.append(s).append(' ');
        return 1;
    }

    interface X {
        default void x() {}
        int XI = log("X");
    }

    interface A extends X {
        default void a() {}
        int AI = log("A");
    }

    interface B extends X {
        default void b() {}
        int BI = log("B");
    }

    interface ND {
        int N = log("ND");
    }

    static class Super {
        static {
            log.append("Super").append(' ');
        }
    }

    static class C extends Super implements A, ND, B {
        static {
            log.append("C").append(' ');
        }
    }

    public static void main(String[] args) throws Exception {
        new C();
        check("Super X A B C ".equals(log.toString()),
                "superclass, recursive left-to-right default-method superinterfaces, then C: " + log);
        System.out.println("PASS (" + passed + " assertions)");
    }
}
