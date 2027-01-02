/*
 * @test
 * @summary JLS 8.2: the members of a class include members inherited from its
 *          direct superinterface types: constants and default methods of an
 *          implemented interface are members of the implementing class.
 * @run main InheritedFromSuperinterface
 */

interface I {
    int X = 1;
    default String m() { return "I.m"; }
}

class C implements I {}

public class InheritedFromSuperinterface {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) {
        C c = new C();
        check(c.X == 1, "interface constant inherited as class member");
        check(c.m().equals("I.m"), "default method callable via class type");
        check(((I) c).m().equals("I.m"), "default method callable via interface type");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
