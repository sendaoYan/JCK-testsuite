/*
 * @test
 * @summary JLS 9.7.4 (Java SE 8): a type annotation is admissible when the
 *          closest simple name is a TypeName, and on the qualifier T of T.U
 *          when U denotes an inner class of T; annotating Object in
 *          java.lang.Object and annotating C in C.D are both legal.
 * @run main AnnotationTypeQualifierAdmissible
 */

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;

public class AnnotationTypeQualifierAdmissible {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    @Target(ElementType.TYPE_USE)
    @Retention(RetentionPolicy.RUNTIME)
    @interface TA {}

    java.lang.@TA Object h;

    static class C {
        class D {}
    }

    @TA C.D x;

    public static void main(String[] args) throws Exception {
        Field fh = AnnotationTypeQualifierAdmissible.class.getDeclaredField("h");
        check(fh.getType() == Object.class, "java.lang.@TA Object has type Object");
        check(fh.getAnnotatedType().getAnnotation(TA.class) != null,
              "@TA on outermost type Object is admissible and retained");

        Field fx = AnnotationTypeQualifierAdmissible.class.getDeclaredField("x");
        check(fx.getType() == C.D.class, "@TA C.D resolves to inner class type C.D");
        check(fx.getAnnotation(TA.class) == null, "TYPE_USE-only annotation is not a field declaration annotation");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
