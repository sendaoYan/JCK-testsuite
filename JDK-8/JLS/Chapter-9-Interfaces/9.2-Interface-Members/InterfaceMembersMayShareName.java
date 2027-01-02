/*
 * @test
 * @summary JLS 9.2 (Java SE 8): an interface may declare a field, a method, and
 *          a member type with the same simple name; they are resolved by
 *          syntactic context.
 * @run main InterfaceMembersMayShareName
 */

public class InterfaceMembersMayShareName {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface C {
        int v = 1;
        int v();
        class v {
            int w = 3;
        }
    }

    static class Impl implements C {
        public int v() { return 2; }
    }

    public static void main(String[] args) {
        check(C.v == 1, "field v referenced in expression context");
        C.v type = new C.v();
        check(type.w == 3, "member type v referenced in type context");
        C c = new Impl();
        check(c.v() == 2, "method v() invoked");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
