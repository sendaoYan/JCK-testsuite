/*
 * @test
 * @summary JLS 9.6.4.3 (Java SE 8): Inherited causes annotations on a class to
 *          be inherited by subclasses; annotations on an interface are not
 *          inherited by classes that implement the interface.
 * @run main InheritedAnnotationNotInheritedFromInterface
 */

import java.lang.annotation.*;

public class InheritedAnnotationNotInheritedFromInterface {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    @Inherited
    @Retention(RetentionPolicy.RUNTIME)
    @interface A {}

    @A interface I {}
    static class Impl implements I {}

    @A static class Base {}
    static class Sub extends Base {}

    public static void main(String[] args) {
        check(I.class.getAnnotation(A.class) != null, "annotation present on interface");
        check(Impl.class.getAnnotation(A.class) == null,
              "@Inherited annotation on interface is not inherited by implementing class");
        check(Base.class.getAnnotation(A.class) != null, "annotation present on class");
        check(Sub.class.getAnnotation(A.class) != null,
              "@Inherited annotation on class is inherited by subclass");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
