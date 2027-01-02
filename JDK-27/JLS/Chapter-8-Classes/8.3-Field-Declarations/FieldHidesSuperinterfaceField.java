/*
 * @test
 * @summary JLS 8.3: a field declared in a class hides any accessible field of
 *          the same name declared in a superinterface; the hidden interface
 *          field is still accessible via a cast to the interface or its name.
 * @run main FieldHidesSuperinterfaceField
 */

interface I { int x = 1; }

class C implements I { int x = 2; }

public class FieldHidesSuperinterfaceField {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) {
        C c = new C();
        check(c.x == 2, "class field hides superinterface field");
        check(((I) c).x == 1, "cast to superinterface accesses hidden field");
        check(I.x == 1, "interface field accessible by interface name");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
