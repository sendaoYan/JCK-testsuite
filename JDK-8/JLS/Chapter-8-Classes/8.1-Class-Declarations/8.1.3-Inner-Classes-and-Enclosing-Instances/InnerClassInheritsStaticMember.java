/*
 * @test
 * @summary JLS 8.1.3 (Java SE 8): an inner class may inherit static members that
 *          are not constant variables even though it cannot declare them.
 * @run main InnerClassInheritsStaticMember
 */
class HasStatic {
    static int j = 100;
}
class Outer {
    class Inner extends HasStatic {
        int f() { return j; }
    }
}
public class InnerClassInheritsStaticMember {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }
    public static void main(String[] args) {
        Outer o = new Outer();
        Outer.Inner i = o.new Inner();
        check(i.f() == 100, "inner class inherits non-constant static member j");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
