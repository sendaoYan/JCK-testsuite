/*
 * @test
 * @summary JLS 9.5 (Java SE 8): if the same member type declaration is
 *          inherited from an interface by multiple paths, the type is
 *          considered to be inherited only once and may be referred to by its
 *          simple name without ambiguity.
 * @run main InterfaceMemberTypeMultiPath
 */

public class InterfaceMemberTypeMultiPath {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface A {
        class C {}
    }
    interface B extends A {}
    interface E extends A {}
    interface D extends B, E {
        C m();
    }
    static class Impl implements D {
        public C m() { return new C(); }
    }

    public static void main(String[] args) {
        check(D.C.class == A.C.class, "member type inherited through multiple paths is single type");
        check(new Impl().m() != null, "simple name C resolves unambiguously");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
