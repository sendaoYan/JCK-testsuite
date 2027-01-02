/*
 * @test
 * @summary JLS 15.11.2 (Java SE 8): super.x accesses the superclass field
 *          even when hidden; Example 15.11.2-1: x, super.x, ((T2)this).x,
 *          ((T1)this).x and ((I)this).x are 3, 2, 2, 1 and 0; T.super.f
 *          accesses the field of the superclass of the lexically enclosing
 *          class T.
 * @run main SuperFieldAccess
 */

public class SuperFieldAccess {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface I { int x = 0; }
    static class T1 implements I { int x = 1; }
    static class T2 extends T1 { int x = 2; }
    static class T3 extends T2 {
        int x = 3;
        void test() {
            check(x == 3, "x");
            check(super.x == 2, "super.x");
            check(((T2) this).x == 2, "((T2)this).x");
            check(((T1) this).x == 1, "((T1)this).x");
            check(((I) this).x == 0, "((I)this).x");
        }
    }

    static class A { int f = 10; }
    static class B extends A {
        int f = 20;
        class Inner {
            int get() { return B.super.f; }
        }
    }
    static class C extends A {
        int f = 30;
        int get() { return super.f; }
    }

    public static void main(String[] args) {
        new T3().test();
        B b = new B();
        check(b.f == 20, "B.f hides A.f");
        check(new B().new Inner().get() == 10, "B.super.f accesses A.f through lexically enclosing B");
        check(new C().f == 30, "C.f hides A.f");
        check(new C().get() == 10, "super.f accesses the hidden superclass field");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
