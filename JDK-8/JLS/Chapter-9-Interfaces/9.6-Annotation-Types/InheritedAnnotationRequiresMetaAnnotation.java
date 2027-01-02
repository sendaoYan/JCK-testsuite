/*
 * @test
 * @summary JLS 9.6.4.3 (Java SE 8): an annotation type without Inherited is
 *          not inherited by subclasses of an annotated class.
 * @run main InheritedAnnotationRequiresMetaAnnotation
 */

import java.lang.annotation.*;

public class InheritedAnnotationRequiresMetaAnnotation {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    @Retention(RetentionPolicy.RUNTIME)
    @interface NotInherited {}

    @NotInherited
    static class Base {}
    static class Sub extends Base {}

    public static void main(String[] args) {
        check(Base.class.getAnnotation(NotInherited.class) != null, "annotation present on base class");
        check(Sub.class.getAnnotation(NotInherited.class) == null,
              "annotation without @Inherited is not inherited by subclass");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
