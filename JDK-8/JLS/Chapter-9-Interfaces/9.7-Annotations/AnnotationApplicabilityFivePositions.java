/*
 * @test
 * @summary JLS 9.7.4 (Java SE 8): in the five declaration contexts where
 *          modifiers immediately precede the type (method, constructor, field,
 *          formal parameter, local variable), an annotation applicable in both
 *          the declaration context and type contexts applies to both the
 *          declaration and the closest type.
 * @run main AnnotationApplicabilityFivePositions
 */

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class AnnotationApplicabilityFivePositions {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    @Target({ElementType.METHOD, ElementType.CONSTRUCTOR, ElementType.FIELD,
             ElementType.PARAMETER, ElementType.LOCAL_VARIABLE, ElementType.TYPE_USE})
    @Retention(RetentionPolicy.RUNTIME)
    @interface All {}

    @All String field;

    @All AnnotationApplicabilityFivePositions(@All String p) {}

    @All String method(@All String p) {
        @All String local = p;   // declaration + type context; only type annotation is stored
        return local;
    }

    public static void main(String[] args) throws Exception {
        Class<?> c = AnnotationApplicabilityFivePositions.class;

        Field f = c.getDeclaredField("field");
        check(f.getAnnotation(All.class) != null, "field declaration annotation");
        check(f.getAnnotatedType().getAnnotation(All.class) != null, "field type annotation");

        Constructor<?> ctor = c.getDeclaredConstructor(String.class);
        check(ctor.getAnnotation(All.class) != null, "constructor declaration annotation");
        check(ctor.getAnnotatedReturnType().getAnnotation(All.class) != null,
              "constructor constructed-object type annotation");
        check(ctor.getParameterAnnotations()[0].length == 1
              && ctor.getParameterAnnotations()[0][0].annotationType() == All.class,
              "constructor parameter declaration annotation");
        check(ctor.getAnnotatedParameterTypes()[0].getAnnotation(All.class) != null,
              "constructor parameter type annotation");

        Method m = c.getDeclaredMethod("method", String.class);
        check(m.getAnnotation(All.class) != null, "method declaration annotation");
        check(m.getAnnotatedReturnType().getAnnotation(All.class) != null,
              "method return type annotation");
        check(m.getParameterAnnotations()[0].length == 1
              && m.getParameterAnnotations()[0][0].annotationType() == All.class,
              "method parameter declaration annotation");
        check(m.getAnnotatedParameterTypes()[0].getAnnotation(All.class) != null,
              "method parameter type annotation");

        AnnotationApplicabilityFivePositions self = new AnnotationApplicabilityFivePositions("x");
        check("x".equals(self.method("x")), "local variable declaration compiles and method works");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
