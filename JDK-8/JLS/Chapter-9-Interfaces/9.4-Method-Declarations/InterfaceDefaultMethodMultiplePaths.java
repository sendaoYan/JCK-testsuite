/*
 * @test
 * @summary JLS 9.4.1.3 (Java SE 8): if the same method declaration is inherited
 *          from an interface by multiple paths, the method is inherited only
 *          once and this causes no compile-time error.
 * @run main InterfaceDefaultMethodMultiplePaths
 */

public class InterfaceDefaultMethodMultiplePaths {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface A {
        default String m() { return "A"; }
    }
    interface B extends A {}
    interface C extends A {}
    interface D extends B, C {}

    public static void main(String[] args) {
        check(new D() {}.m().equals("A"), "same default method inherited through two paths");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
