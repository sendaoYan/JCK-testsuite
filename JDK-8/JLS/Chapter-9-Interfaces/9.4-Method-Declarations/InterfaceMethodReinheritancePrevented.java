/*
 * @test
 * @summary JLS 9.4.1 (Java SE 8): if a superinterface overrides a default
 *          method inherited from another superinterface, a subinterface does
 *          not re-inherit the overridden declaration along another path.
 * @run main InterfaceMethodReinheritancePrevented
 */

public class InterfaceMethodReinheritancePrevented {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface Top {
        default String name() { return "Top"; }
    }
    interface Left extends Top {
        default String name() { return "Left"; }
    }
    interface Right extends Top {}
    interface Bottom extends Left, Right {}
    interface BottomReversed extends Right, Left {}

    public static void main(String[] args) {
        check(new Right() {}.name().equals("Top"), "Right inherits Top.name()");
        check(new Bottom() {}.name().equals("Left"),
              "Bottom inherits Left.name() rather than re-inheriting Top.name() via Right");
        check(new BottomReversed() {}.name().equals("Left"),
              "order of superinterfaces does not change overriding result");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
