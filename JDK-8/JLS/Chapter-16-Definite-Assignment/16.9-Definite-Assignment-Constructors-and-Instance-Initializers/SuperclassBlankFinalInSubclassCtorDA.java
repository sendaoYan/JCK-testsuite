/*
 * @test
 * @summary JLS 16.9 (Java SE 8): a blank final field V declared in a
 *          superclass of C is definitely assigned before the body of a
 *          constructor of C, so a subclass constructor may read it.
 * @run main SuperclassBlankFinalInSubclassCtorDA
 */

public class SuperclassBlankFinalInSubclassCtorDA {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class A {
        final int f;
        A() { f = 1; }
    }

    static class B extends A {
        int read;
        B() {
            super();
            int x = f;
            read = x;
        }
    }

    public static void main(String[] args) {
        B b = new B();
        check(b.f == 1 && b.read == 1, "subclass constructor reads superclass blank final");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
