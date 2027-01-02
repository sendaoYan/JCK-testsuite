/*
 * @test
 * @summary JLS 9.4.1.1 (Java SE 8): an overridden default method can be
 *          accessed using a method invocation whose qualifier is the keyword
 *          super qualified by a superinterface name.
 * @run main DefaultMethodSuperQualified
 */

public class DefaultMethodSuperQualified {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface A {
        default String m() { return "A"; }
    }
    interface B extends A {
        default String m() { return "B+" + A.super.m(); }
    }
    static class C implements B {}
    static class D implements A {
        public String m() { return "D+" + A.super.m(); }
    }

    public static void main(String[] args) {
        check(new B() {}.m().equals("B+A"), "subinterface calls A.super.m()");
        check(new C().m().equals("B+A"), "class inherits B.m() which calls A.super.m()");
        check(new D().m().equals("D+A"), "class calls A.super.m() in overriding method");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
