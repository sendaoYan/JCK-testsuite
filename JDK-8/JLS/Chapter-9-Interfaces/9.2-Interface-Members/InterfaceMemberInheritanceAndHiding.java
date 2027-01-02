/*
 * @test
 * @summary JLS 9.2 (Java SE 8): an interface inherits members from its
 *          superinterfaces except those hidden or overridden by declarations in
 *          the interface itself; a subinterface field hides a superinterface
 *          field of the same name and an overriding default method wins.
 * @run main InterfaceMemberInheritanceAndHiding
 */

public class InterfaceMemberInheritanceAndHiding {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface A {
        int X = 1;
        default String m() { return "A"; }
    }

    interface B extends A {
        int X = 2;
        default String m() { return "B"; }
    }

    public static void main(String[] args) {
        check(A.X == 1, "A.X");
        check(B.X == 2, "B.X hides A.X");
        check(((A) new B() {}).m().equals("B"), "B default method overrides A");
        check(new B() {}.X == 2, "field access through B instance");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
