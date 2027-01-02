/*
 * @test
 * @summary JLS 9.7.4: annotations may appear on declarations and type uses,
 *          including class, method, field, parameter, local variable, and type
 *          parameter positions; when an annotation interface is applicable both
 *          in a declaration context and in type contexts, it applies to both the
 *          declaration and the closest type.
 * @run main WhereAnnotationsMayAppear
 */

import java.lang.annotation.Annotation;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.TypeVariable;

public class WhereAnnotationsMayAppear {
    @Target({ElementType.TYPE_USE, ElementType.TYPE_PARAMETER, ElementType.FIELD,
             ElementType.METHOD, ElementType.PARAMETER, ElementType.LOCAL_VARIABLE})
    @Retention(RetentionPolicy.RUNTIME)
    @interface A {}

    @A
    static class C<@A T> {
        @A String field;

        @A T identity(@A T t) {
            // A local variable declaration allows declaration and type
            // annotations in source, but only type annotations are stored in
            // the class file, so this position is checked at compile time only.
            @A T local = t;
            return local;
        }
    }

    public static void main(String[] args) throws Exception {
        if (C.class.getAnnotation(A.class) == null)
            throw new AssertionError("class declaration annotation");

        TypeVariable<?> tv = C.class.getTypeParameters()[0];
        if (tv.getAnnotation(A.class) == null)
            throw new AssertionError("type parameter declaration annotation");

        Field f = C.class.getDeclaredField("field");
        if (f.getAnnotation(A.class) == null)
            throw new AssertionError("field declaration annotation");
        if (f.getAnnotatedType().getAnnotation(A.class) == null)
            throw new AssertionError("field type annotation");

        Method m = C.class.getDeclaredMethod("identity", Object.class);
        if (m.getAnnotation(A.class) == null)
            throw new AssertionError("method declaration annotation");
        if (m.getAnnotatedReturnType().getAnnotation(A.class) == null)
            throw new AssertionError("method return type annotation");

        Annotation[][] parameterAnnotations = m.getParameterAnnotations();
        if (parameterAnnotations.length != 1 || parameterAnnotations[0].length != 1
                || parameterAnnotations[0][0].annotationType() != A.class)
            throw new AssertionError("parameter declaration annotation");
        if (m.getAnnotatedParameterTypes()[0].getAnnotation(A.class) == null)
            throw new AssertionError("parameter type annotation");

        System.out.println("PASS");
    }
}
