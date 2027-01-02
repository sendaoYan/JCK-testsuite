/*
 * @test
 * @summary JLS 8.3.2 (Java SE 8): an instance variable initializer may use the
 *          keyword super.
 * @run main InstanceFieldInitializerMayUseSuper
 */
class Base {
    int value() { return 42; }
}
public class InstanceFieldInitializerMayUseSuper extends Base {
    int w = super.value();
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }
    public static void main(String[] args) {
        InstanceFieldInitializerMayUseSuper o = new InstanceFieldInitializerMayUseSuper();
        check(o.w == 42, "instance variable initializer invoked super.value()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
