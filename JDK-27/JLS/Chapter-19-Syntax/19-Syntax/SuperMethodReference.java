/*
 * @test
 * @summary JLS 19 (MethodReference): the grammar includes super ::
 *          [TypeArguments] Identifier and TypeName . super ::
 *          [TypeArguments] Identifier; the unqualified form refers to the
 *          superclass of the enclosing class and the qualified form to the
 *          named enclosing class's superclass, with optional explicit type
 *          arguments for a generic method.
 * @run main SuperMethodReference
 */

import java.util.function.Function;
import java.util.function.Supplier;

public class SuperMethodReference {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class A {
        String g() { return "A"; }
        <T> T id(T t) { return t; }
    }

    static class B extends A {
        String g() { return "B"; }
        Supplier<String> f1 = super::g;
        Function<String, String> f2 = super::<String>id;

        class Inner {
            Supplier<String> f3 = B.super::g;
            Function<String, String> f4 = B.super::<String>id;
        }
    }

    public static void main(String[] args) {
        B b = new B();
        B.Inner in = b.new Inner();
        check("A".equals(b.f1.get()), "super::g invokes A.g");
        check("x".equals(b.f2.apply("x")), "super::<String>id invokes generic method");
        check("A".equals(in.f3.get()), "B.super::g invokes A.g from inner class");
        check("y".equals(in.f4.apply("y")), "B.super::<String>id invokes generic method");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
