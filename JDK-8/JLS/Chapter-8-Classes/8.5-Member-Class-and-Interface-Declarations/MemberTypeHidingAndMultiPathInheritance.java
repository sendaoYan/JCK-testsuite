/*
 * @test
 * @summary JLS 8.5 (Java SE 8): a member type declared in a class hides accessible
 *          member types with the same name in superclasses, and a member type
 *          inherited along multiple interface paths is inherited only once.
 * @run main MemberTypeHidingAndMultiPathInheritance
 */

public class MemberTypeHidingAndMultiPathInheritance {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class Parent {
        static class C {
            String who() { return "Parent.C"; }
        }
    }

    static class Child extends Parent {
        static class C {
            String who() { return "Child.C"; }
        }
    }

    interface P {
        class C {
            String who() { return "P.C"; }
        }
    }

    interface Q extends P {}

    static class R implements P, Q {
        C c = new C();   // inherited through two paths, but only once: not ambiguous
    }

    public static void main(String[] args) {
        check(!Child.C.class.equals(Parent.C.class), "Child.C hides Parent.C as a distinct type");
        check(Child.C.class.getDeclaringClass() == Child.class, "hiding member type is declared in Child");
        check("Child.C".equals(new Child.C().who()), "Child.C behavior");
        check("Parent.C".equals(new Parent.C().who()), "Parent.C remains accessible by qualified name");

        R r = new R();
        check(r.c != null && r.c instanceof P.C, "simple name C resolves unambiguously in R");
        check(P.C.class.equals(Q.C.class), "same member type inherited via two paths is one type");
        check("P.C".equals(r.c.who()), "inherited member type behavior");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
