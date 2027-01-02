/*
 * @test
 * @summary JLS 9.6 (Java SE 8): the direct superinterface of every annotation
 *          type is java.lang.annotation.Annotation; a subinterface of an
 *          annotation type is never itself an annotation type; inherited
 *          Annotation methods do not define elements of the annotation type.
 * @run main AnnotationTypeStructure
 */

import java.lang.annotation.Annotation;

public class AnnotationTypeStructure {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    @interface A {
        int value();
    }

    interface B extends A {}

    public static void main(String[] args) {
        check(A.class.isAnnotation(), "A is an annotation type");
        check(A.class.getInterfaces().length == 1 && A.class.getInterfaces()[0] == Annotation.class,
              "direct superinterface of annotation type is Annotation");
        check(A.class.getDeclaredMethods().length == 1
              && A.class.getDeclaredMethods()[0].getName().equals("value"),
              "only explicitly declared methods are elements of A");
        check(!B.class.isAnnotation(), "subinterface of annotation type is not an annotation type");
        check(B.class.getInterfaces().length == 1 && B.class.getInterfaces()[0] == A.class,
              "normal interface may extend annotation type");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
