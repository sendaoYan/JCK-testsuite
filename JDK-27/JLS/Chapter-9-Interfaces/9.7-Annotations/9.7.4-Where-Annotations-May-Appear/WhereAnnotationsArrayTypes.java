/*
 * @test
 * @summary JLS 9.7.4: type annotations can apply to an array type or any
 *          component type thereof; in the declaration "C int A [] B [] f",
 *          annotation A applies to int[][], annotation B to its component
 *          type int[], and annotation C to the element type int.
 * @run main WhereAnnotationsArrayTypes
 */

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.AnnotatedArrayType;
import java.lang.reflect.AnnotatedType;
import java.lang.reflect.Field;

public class WhereAnnotationsArrayTypes {
    @Target(ElementType.TYPE_USE)
    @Retention(RetentionPolicy.RUNTIME)
    @interface A {}

    @Target(ElementType.TYPE_USE)
    @Retention(RetentionPolicy.RUNTIME)
    @interface B {}

    @Target(ElementType.TYPE_USE)
    @Retention(RetentionPolicy.RUNTIME)
    @interface C {}

    @C int @A [] @B [] f;

    public static void main(String[] args) throws Exception {
        Field field = WhereAnnotationsArrayTypes.class.getDeclaredField("f");
        AnnotatedType outer = field.getAnnotatedType();
        if (outer.getAnnotation(A.class) == null)
            throw new AssertionError("@A on outer array type");
        AnnotatedType component1 = ((AnnotatedArrayType) outer).getAnnotatedGenericComponentType();
        if (component1.getAnnotation(B.class) == null)
            throw new AssertionError("@B on component array type");
        AnnotatedType component2 = ((AnnotatedArrayType) component1).getAnnotatedGenericComponentType();
        if (component2.getAnnotation(C.class) == null)
            throw new AssertionError("@C on element type");
        System.out.println("PASS");
    }
}
