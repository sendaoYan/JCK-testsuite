/*
 * @test
 * @summary JLS 9.7.4 (Java SE 8): an annotation whose type is applicable both
 *          in the field declaration context and in type contexts applies to both
 *          the declaration and the closest type; an annotation applicable only
 *          in one context applies only there.
 * @run main AnnotationDeclarationAndTypeApplicability
 */

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;

public class AnnotationDeclarationAndTypeApplicability {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    @Target({ElementType.FIELD, ElementType.TYPE_USE})
    @Retention(RetentionPolicy.RUNTIME)
    @interface Both {}

    @Target(ElementType.TYPE_USE)
    @Retention(RetentionPolicy.RUNTIME)
    @interface TypeOnly {}

    @Target(ElementType.FIELD)
    @Retention(RetentionPolicy.RUNTIME)
    @interface FieldOnly {}

    @Both String fBoth;
    @TypeOnly String fType;
    @FieldOnly String fField;

    public static void main(String[] args) throws Exception {
        Field both = AnnotationDeclarationAndTypeApplicability.class.getDeclaredField("fBoth");
        check(both.getAnnotation(Both.class) != null, "FIELD+TYPE_USE annotation applies to field declaration");
        check(both.getAnnotatedType().getAnnotation(Both.class) != null,
              "FIELD+TYPE_USE annotation also applies to closest type String");

        Field type = AnnotationDeclarationAndTypeApplicability.class.getDeclaredField("fType");
        check(type.getAnnotation(TypeOnly.class) == null, "TYPE_USE-only annotation is not a declaration annotation");
        check(type.getAnnotatedType().getAnnotation(TypeOnly.class) != null,
              "TYPE_USE-only annotation applies to closest type String");

        Field field = AnnotationDeclarationAndTypeApplicability.class.getDeclaredField("fField");
        check(field.getAnnotation(FieldOnly.class) != null, "FIELD-only annotation applies to declaration");
        check(field.getAnnotatedType().getAnnotation(FieldOnly.class) == null,
              "FIELD-only annotation does not apply to the type");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
