/*
 * @test
 * @summary JLS 8.4.5: void is return-type-substitutable for void, so a void
 *          method overrides another void method.
 * @run main VoidReturnTypeOverride
 */
class Base { void m() { } }
public class VoidReturnTypeOverride extends Base {
    static boolean overridden;
    @Override void m() { overridden = true; }
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }
    public static void main(String[] args) {
        VoidReturnTypeOverride t = new VoidReturnTypeOverride();
        t.m();
        check(overridden, "void return type overrides void");
        // Dynamic dispatch through the superclass type also reaches the override.
        overridden = false;
        Base b = t;
        b.m();
        check(overridden, "dynamic dispatch through base type reaches override");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
