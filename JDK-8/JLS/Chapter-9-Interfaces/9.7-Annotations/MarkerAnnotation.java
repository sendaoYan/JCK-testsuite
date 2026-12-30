/*
 * @test
 * @summary JLS 9.7.2 (Java SE 8): a marker annotation type has no elements and
 *          may be written without a parenthesized element-value list; an
 *          annotation type whose elements all have default values may likewise
 *          be used with the marker-annotation form.
 * @run main MarkerAnnotation
 */

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

public class MarkerAnnotation {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    @Retention(RetentionPolicy.RUNTIME)
    @interface Marker {}

    @Retention(RetentionPolicy.RUNTIME)
    @interface AllDefault { int value() default 7; }

    @Marker
    static class C {}

    @Marker()
    static class E {}

    @AllDefault
    static class D {}

    public static void main(String[] args) {
        check(C.class.isAnnotationPresent(Marker.class), "marker annotation without parentheses is present");
        check(E.class.isAnnotationPresent(Marker.class), "marker annotation with empty parentheses is present");
        AllDefault a = D.class.getAnnotation(AllDefault.class);
        check(a != null && a.value() == 7, "all-default annotation used as marker supplies default value");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
