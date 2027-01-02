/*
 * @test
 * @summary JLS 9.4.1.3 (Java SE 8): a compile-time error caused by inheriting
 *          an abstract and a default method with override-equivalent
 *          signatures can be avoided by declaring a new method that overrides,
 *          and thus prevents the inheritance of, all conflicting methods.
 * @run main InterfaceOverrideResolvesConflict
 */

public class InterfaceOverrideResolvesConflict {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface A {
        default void m() {}
    }
    interface B {
        void m();
    }
    interface Z extends A, B {
        void m();   // resolves the conflict
    }
    static class Impl implements Z {
        int calls;
        public void m() { calls++; }
    }

    public static void main(String[] args) {
        Impl impl = new Impl();
        Z z = impl;
        z.m();
        check(impl.calls == 1, "overriding declaration resolves conflict and is abstract");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
