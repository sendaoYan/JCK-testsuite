/*
 * @test
 * @summary JLS 6.1 (Java SE 8): in the non-generic contexts the identifier C
 *          of a generic type denotes the non-generic type C, not a raw type,
 *          so no unchecked/raw-type warnings are produced. A non-generic type
 *          is not a raw type.
 * @compile -Xlint:unchecked -Werror Box.java NonGenericContexts.java
 * @run main ngc2.NonGenericContexts
 */

package ngc2;

import java.util.function.Supplier;
import ngc.Box;
import static ngc.Box.sv;

public class NonGenericContexts {
    static int passed = 0;
    static void check(boolean c, String w) { if (c) passed++; else throw new AssertionError(w); }

    Class<?> c = Box.class;                // to the left of .class
    int v = Box.sv;                        // qualified expression name (postfix)
    int w = sv;                            // single-static-import of a member
    int m = Box.make();                    // qualified method invocation
    Box<String> b = new Box<String>();     // parameterized use
    Supplier<Box<String>> s = Box::new;
    Supplier<Object> s2 = Box::new;

    public static void main(String[] args) {
        NonGenericContexts t = new NonGenericContexts();
        check(t.c == Box.class, "Box.class");
        check(t.v == 1 && t.w == 1, "Box.sv and static-imported sv");
        check(t.m == 2, "Box.make()");
        check(t.b.getClass() == Box.class,
              "new Box<String>().getClass() == Box.class");
        check(t.s.get().getClass() == Box.class, "Box::new");
        Box<String> bb = new Box<String>();
        Box.Inner inner = bb.new Inner();
        check(inner.outer() == bb, "Box.this in a nested class");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
