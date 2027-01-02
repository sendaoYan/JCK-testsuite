/*
 * @test
 * @summary JLS 6.1: the non-generic contexts where a reference to a generic
 *          class denotes the class itself: single-type-import, single-static-
 *          import and static-import-on-demand declarations, permits clause,
 *          constructor declaration name, after @ in an annotation, class
 *          literal, qualified this, qualified super field/method/method
 *          reference, and qualified static member access.
 * @compile NonGenericContextsPositive.java
 * @run main ngc.NonGenericContextsPositive
 */

package ngc;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.ArrayList;
import static ngc.Box.kind;
import static ngc.Box.*;

sealed interface S permits Box {}

final class Box<T> implements S {
    static String kind = "box";
    T value;
    Box(T t) { value = t; }   // constructor name Box, not Box<T>
}

class Base<T> {
    protected int f = 5;
    protected void m() {}
}

class Outer<T> extends Base<T> {
    class Inner {
        int a = Outer.super.f;          // qualified superclass field access
        void b() { Outer.super.m(); }   // qualified superclass method invocation
        Runnable c = Outer.super::m;    // qualified superclass method reference
        Object d = Outer.this;          // qualified this
    }
}

@Retention(RetentionPolicy.RUNTIME)
@interface A {}

@A
class Holder<T> {}

public class NonGenericContextsPositive {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        // Single-type-import of a generic class, and non-generic class literal.
        check(Box.class.getName().equals("ngc.Box"), "class literal of generic class");

        // Single-static-import / static-import-on-demand and qualified static access.
        check(kind.equals("box"), "single-static-import of static field of generic class");
        check(Box.kind.equals("box"), "qualified static member access via generic class name");

        // Constructor name and permits clause (Box implements S).
        S s = new Box<String>("v");
        check(s instanceof Box, "permits clause names generic class");

        // Qualified this/super in an inner class of a generic class.
        Outer<String> outer = new Outer<String>();
        Outer<String>.Inner inner = outer.new Inner();
        check(inner.a == 5, "qualified superclass field");
        check(inner.d == outer, "qualified this");
        inner.b();
        inner.c.run();

        // Annotation after @ and annotated generic class.
        check(new Holder<String>().getClass().getAnnotation(A.class) != null, "annotation @A");

        // ArrayList imported by a single-type-import declaration.
        check(new ArrayList<String>().isEmpty(), "single-type-import of generic class");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
