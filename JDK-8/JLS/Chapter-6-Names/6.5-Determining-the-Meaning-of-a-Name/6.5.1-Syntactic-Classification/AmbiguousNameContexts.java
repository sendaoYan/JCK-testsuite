/*
 * @test
 * @summary JLS 6.5.1 (Java SE 8): contexts that syntactically classify a name
 *          as an AmbiguousName: the default value clause of an annotation
 *          type element declaration, the right-hand side of an element-value
 *          pair, and to the left of :: in a method reference expression.
 * @run main AmbiguousNameContexts
 */

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.function.Supplier;

public class AmbiguousNameContexts {
    static int passed = 0;
    static void check(boolean c, String w) { if (c) passed++; else throw new AssertionError(w); }

    static final int K = 42;

    @Retention(RetentionPolicy.RUNTIME)
    @interface A {
        int v() default K;   // AmbiguousName in a default value clause
    }

    static class C {
        static int m() { return 7; }
    }

    @A(v = K)                // AmbiguousName to the right of "=" in an element-value pair
    static class Annotated {}

    public static void main(String[] args) throws Exception {
        check(Annotated.class.getAnnotation(A.class).v() == 42, "@A(v = K) value");
        check(A.class.getMethod("v").getDefaultValue().equals(Integer.valueOf(42)),
              "default value K");
        Supplier<Integer> ref = C::m;   // C is an AmbiguousName to the left of "::"
        check(ref.get() == 7, "method reference C::m");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
