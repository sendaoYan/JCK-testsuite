/*
 * @test
 * @summary JLS 9.3 (Java SE 8): if an interface declares a field with the same
 *          name as an accessible field of a superinterface, the declaration
 *          hides the superinterface field; the hidden field remains accessible
 *          through the superinterface name.
 * @run main InterfaceFieldHiding
 */

public class InterfaceFieldHiding {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface A { int X = 1; }
    interface B extends A { int X = 2; }

    public static void main(String[] args) {
        check(A.X == 1, "superinterface field value");
        check(B.X == 2, "subinterface field hides superinterface field");
        check(new B() {}.X == 2, "field access through B uses hiding declaration");
        check(((A) new B() {}).X == 1, "field access through A uses hidden declaration");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
