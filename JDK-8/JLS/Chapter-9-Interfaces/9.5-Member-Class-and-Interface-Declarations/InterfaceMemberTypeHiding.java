/*
 * @test
 * @summary JLS 9.5 (Java SE 8): if an interface declares a member type with a
 *          certain name, the declaration hides accessible declarations of
 *          member types with the same name in superinterfaces.
 * @run main InterfaceMemberTypeHiding
 */

public class InterfaceMemberTypeHiding {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface A {
        class C { static String id() { return "A"; } }
    }
    interface B extends A {
        class C { static String id() { return "B"; } }
    }

    public static void main(String[] args) {
        check(A.C.id().equals("A"), "A.C");
        check(B.C.id().equals("B"), "B.C hides A.C");
        check(!B.C.class.equals(A.C.class), "hidden and hiding types are distinct Class objects");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
