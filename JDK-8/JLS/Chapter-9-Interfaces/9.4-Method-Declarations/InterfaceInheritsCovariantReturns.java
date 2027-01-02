/*
 * @test
 * @summary JLS 9.4.1.3 (Java SE 8): when an interface inherits several abstract
 *          methods with override-equivalent signatures and one return type is
 *          return-type-substitutable for the others, no error occurs and the
 *          interface inherits all of the methods.
 * @run main InterfaceInheritsCovariantReturns
 */

public class InterfaceInheritsCovariantReturns {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface X {
        Object m();
    }
    interface Y {
        String m();
    }
    interface Z extends X, Y {}
    static class Impl implements Z {
        public String m() { return "z"; }
    }

    public static void main(String[] args) {
        Z z = new Impl();
        String s = z.m();
        check(s.equals("z"), "covariant return inherited without conflict");
        check(((X) z).m().equals("z"), "call through X");
        check(((Y) z).m().equals("z"), "call through Y");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
