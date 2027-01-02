/*
 * @test
 * @summary JLS 16.8 (Java SE 8): a blank static final field V declared in a
 *          superclass of C is definitely assigned before every static
 *          initializer of C; a subclass static initializer may therefore read
 *          a superclass blank static final field.
 * @run main SuperclassBlankStaticFinalInSubclassInitDA
 */

public class SuperclassBlankStaticFinalInSubclassInitDA {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class A {
        static final int V;
        static { V = 1; }
    }

    static class B extends A {
        static int seen;
        static { seen = V; }
    }

    public static void main(String[] args) {
        check(B.seen == 1, "subclass static initializer reads superclass blank static final");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
