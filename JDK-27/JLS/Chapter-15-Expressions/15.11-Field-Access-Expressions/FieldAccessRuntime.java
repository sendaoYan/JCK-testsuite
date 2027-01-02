/*
 * @test
 * @summary JLS 15.11.1/15.11.2: instance field access through a null Primary
 *          throws NullPointerException, a static field accessed through a
 *          null Primary does not throw (the Primary is evaluated and
 *          discarded), field access is resolved from the type of the Primary,
 *          super.f accesses the superclass field, and T.super.f accesses the
 *          superclass field of the enclosing instance T.
 * @run main FieldAccessRuntime
 */

public class FieldAccessRuntime {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class Holder { int x = 5; }

    static class Base { int f = 1; }
    static class Mid extends Base {
        int f = 2;
        class Inner {
            int g() { return Mid.super.f; }
        }
    }

    interface I { int x = 0; }
    static class T1 implements I { int x = 1; }
    static class T2 extends T1 { int x = 2; }
    static class T3 extends T2 {
        int x = 3;
        int[] all() {
            return new int[] { x, super.x, ((T2) this).x, ((T1) this).x, ((I) this).x };
        }
    }

    static String mountain = "Chocorua";
    static boolean printedMount;
    static FieldAccessRuntime favorite() {
        System.out.print("Mount ");
        printedMount = true;
        return null;
    }

    public static void main(String[] args) {
        // instance field through null Primary throws NPE
        Holder h = null;
        boolean npe = false;
        try {
            int v = h.x;
        } catch (NullPointerException e) {
            npe = true;
        }
        check(npe, "null Primary throws NPE for instance field");

        // Example 15.11.1-2: static field through null Primary does not throw
        printedMount = false;
        String m = favorite().mountain;
        check("Chocorua".equals(m) && printedMount,
                "static field via null Primary: Primary evaluated, no NPE");
        System.out.println();

        // Example 15.11.2-1: super and casts select fields by static type
        int[] vals = new T3().all();
        check(vals[0] == 3 && vals[1] == 2 && vals[2] == 2
                && vals[3] == 1 && vals[4] == 0,
                "x / super.x / cast field access by static type");

        // T.super.f accesses the superclass field of the enclosing instance
        Mid mid = new Mid();
        check(mid.new Inner().g() == 1, "Mid.super.f == 1");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
