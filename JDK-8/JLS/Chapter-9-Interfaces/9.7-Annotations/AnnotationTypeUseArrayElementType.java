/*
 * @test
 * @summary JLS 9.7.4 (Java SE 8): for an annotation Foo before "<T> int[] m()", the type written for
 *          the declared entity is int[], so an annotation Foo applies to the
 *          element type int, the type closest to the annotation.
 * @run main AnnotationTypeUseArrayElementType
 */

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.AnnotatedArrayType;
import java.lang.reflect.AnnotatedType;
import java.lang.reflect.Method;

public class AnnotationTypeUseArrayElementType {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    @Target(ElementType.TYPE_USE)
    @Retention(RetentionPolicy.RUNTIME)
    @interface TA {}

    @TA <T> int[] m() { return new int[1]; }

    public static void main(String[] args) throws Exception {
        Method m = AnnotationTypeUseArrayElementType.class.getDeclaredMethod("m");
        check(m.getAnnotation(TA.class) == null, "TYPE_USE-only annotation is not a method declaration annotation");
        AnnotatedType rt = m.getAnnotatedReturnType();
        check(rt instanceof AnnotatedArrayType, "return type is an array type");
        check(rt.getAnnotation(TA.class) == null, "@TA is not on the array type itself");
        AnnotatedType elem = ((AnnotatedArrayType) rt).getAnnotatedGenericComponentType();
        check(elem.getType() == int.class, "element type is int");
        check(elem.getAnnotation(TA.class) != null, "@TA applies to closest type: element type int");
        AnnotationTypeUseArrayElementType self = new AnnotationTypeUseArrayElementType();
        check(m.invoke(self).getClass() == int[].class, "method still returns int[]");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
