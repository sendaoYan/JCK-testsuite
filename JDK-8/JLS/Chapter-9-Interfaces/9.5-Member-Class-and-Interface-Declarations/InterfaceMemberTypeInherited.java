/*
 * @test
 * @summary JLS 9.5 (Java SE 8): an interface inherits from its direct
 *          superinterfaces all non-private member types that are accessible to
 *          code in the interface and not hidden by a declaration in the
 *          interface.
 * @run main InterfaceMemberTypeInherited
 */

public class InterfaceMemberTypeInherited {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface P {
        class C { static String id() { return "P"; } }
    }
    interface Q extends P {}

    public static void main(String[] args) {
        check(Q.C.class == P.C.class, "Q inherits member type C from P");
        check(Q.C.id().equals("P"), "inherited member type usable through subinterface");
        Q.C c = new Q.C();
        check(c != null, "inherited member type instantiable via subinterface name");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
